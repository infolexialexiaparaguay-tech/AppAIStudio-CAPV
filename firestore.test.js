import { describe, it, before, after, beforeEach } from "node:test";
import fs from "node:fs";
import { createRequire } from "node:module";

const require = createRequire(import.meta.url);

function resolveModule(pkg) {
  try {
    return require(pkg);
  } catch {
    return require(`/usr/local/lib/node_modules/@firebase/rules-unit-testing/node_modules/${pkg}`);
  }
}

const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds
} = (() => {
  try {
    return require("@firebase/rules-unit-testing");
  } catch {
    return require("/usr/local/lib/node_modules/@firebase/rules-unit-testing");
  }
})();

const {
  doc,
  getDoc,
  setDoc,
  updateDoc,
  deleteDoc,
  collection,
  getDocs,
  serverTimestamp
} = resolveModule("firebase/firestore");

const PROJECT_ID = "gen-lang-client-0930140689";

let testEnv;

before(async () => {
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      host: "127.0.0.1",
      port: 8085,
      rules: fs.readFileSync("firestore.rules", "utf8")
    }
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  await testEnv.clearFirestore();
});

function dbFor(uid) {
  const ctx = uid ? testEnv.authenticatedContext(uid) : testEnv.unauthenticatedContext();
  return ctx.firestore();
}

describe("LexIA Paraguay Firestore Security Rules", () => {
  it("denies unauthenticated access to profiles and user subcollections", async () => {
    const anonDb = dbFor(null);
    await assertFails(getDoc(doc(anonDb, "users", "user-a")));
    await assertFails(
      setDoc(doc(anonDb, "users", "user-a"), {
        uid: "user-a",
        displayName: "Anon",
        email: "anon@example.com",
        activePlan: "explorar",
        seededDefaults: false,
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp()
      })
    );
    await assertFails(getDocs(collection(anonDb, "users", "user-a", "expedientes")));
  });

  it("allows owner to create, read, and update their profile while blocking cross-user access and invalid plans", async () => {
    const dbA = dbFor("user-a");
    const dbB = dbFor("user-b");

    await assertSucceeds(
      setDoc(doc(dbA, "users", "user-a"), {
        uid: "user-a",
        displayName: "Dr. Juan Pérez",
        email: "juan@lexiapy.com",
        activePlan: "explorar",
        seededDefaults: false,
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp()
      })
    );

    await assertSucceeds(getDoc(doc(dbA, "users", "user-a")));
    await assertFails(getDoc(doc(dbB, "users", "user-a")));
    await assertFails(getDocs(collection(dbA, "users")));

    await assertSucceeds(
      updateDoc(doc(dbA, "users", "user-a"), {
        activePlan: "pro",
        updatedAt: serverTimestamp()
      })
    );

    await assertFails(
      updateDoc(doc(dbA, "users", "user-a"), {
        activePlan: "enterprise_hack",
        updatedAt: serverTimestamp()
      })
    );

    await assertFails(
      setDoc(doc(dbA, "users", "user-a"), {
        uid: "user-a",
        displayName: "Dr. Juan Pérez",
        email: "juan@lexiapy.com",
        activePlan: "explorar",
        seededDefaults: false,
        extraPrivilege: "admin",
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp()
      })
    );

    await assertFails(deleteDoc(doc(dbA, "users", "user-a")));
  });

  it("enforces owner isolation and schema validation on expedientes subcollection", async () => {
    const dbA = dbFor("user-a");
    const dbB = dbFor("user-b");

    // Empty subcollection list works for owner, denied for other users
    await assertSucceeds(getDocs(collection(dbA, "users", "user-a", "expedientes")));
    await assertFails(getDocs(collection(dbB, "users", "user-a", "expedientes")));

    const expRef = doc(dbA, "users", "user-a", "expedientes", "exp-1");
    await assertSucceeds(
      setDoc(expRef, {
        uid: "user-a",
        numero: "142/2025",
        caratula: "Banco Continental c/ Pérez",
        ultimoProveido: "Autos para resolver",
        juzgado: "Juzgado 4° Turno",
        fechaControl: "10/12/2026",
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp()
      })
    );

    // Reject spoofed id field
    await assertFails(
      setDoc(doc(dbA, "users", "user-a", "expedientes", "exp-bad"), {
        id: "exp-bad",
        uid: "user-a",
        numero: "999/2025",
        caratula: "Test",
        ultimoProveido: "Test",
        juzgado: "CSJ",
        fechaControl: "Hoy",
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp()
      })
    );

    // Cross-user update and delete denied
    await assertFails(
      updateDoc(doc(dbB, "users", "user-a", "expedientes", "exp-1"), {
        fechaControl: "Hacked",
        updatedAt: serverTimestamp()
      })
    );
    await assertFails(deleteDoc(doc(dbB, "users", "user-a", "expedientes", "exp-1")));

    // Owner update (preserving createdAt) and delete succeed
    await assertSucceeds(
      updateDoc(expRef, {
        fechaControl: "Controlado 10/12/2026 15:00",
        updatedAt: serverTimestamp()
      })
    );
    await assertSucceeds(deleteDoc(expRef));
  });

  it("enforces owner isolation and schema validation on calcHistory and chatMessages", async () => {
    const dbA = dbFor("user-a");
    const dbB = dbFor("user-b");

    await assertSucceeds(
      setDoc(doc(dbA, "users", "user-a", "calcHistory", "calc-1"), {
        uid: "user-a",
        modulo: "Honorarios",
        resumen: "1ª Instancia: Gs. 5.000.000",
        fecha: "10/12 14:30",
        createdAt: serverTimestamp()
      })
    );
    await assertFails(getDocs(collection(dbB, "users", "user-a", "calcHistory")));

    await assertSucceeds(
      setDoc(doc(dbA, "users", "user-a", "chatMessages", "msg-1"), {
        uid: "user-a",
        text: "¿Cuál es el plazo de apelación?",
        fromUser: true,
        hasError: false,
        createdAt: serverTimestamp()
      })
    );
    await assertFails(
      setDoc(doc(dbA, "users", "user-a", "chatMessages", "msg-bad"), {
        uid: "user-b",
        text: "Spoof",
        fromUser: true,
        hasError: false,
        createdAt: serverTimestamp()
      })
    );
    await assertSucceeds(deleteDoc(doc(dbA, "users", "user-a", "chatMessages", "msg-1")));
  });

  it("denies reads and writes on arbitrary undeclared collections", async () => {
    const dbA = dbFor("user-a");
    await assertFails(getDoc(doc(dbA, "admin", "secrets")));
    await assertFails(setDoc(doc(dbA, "public_logs", "log1"), { text: "nope" }));
  });
});
