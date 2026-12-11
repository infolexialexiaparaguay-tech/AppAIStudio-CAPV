# Manual de Funciones y Guía de Uso — LexIA Paraguay

**LexIA Paraguay** es una suite jurídica corporativa nativa para Android diseñada específicamente para el ordenamiento jurídico de la República del Paraguay. Combina calculadoras arancelarias y laborales actualizadas, consulta jurisprudencial, generador interactivo de contratos, anonimización local, vigilancia de expedientes judiciales y un motor de Inteligencia Artificial jurídica en tiempo real (**Firebase AI Logic / Gemini**).

---

## 1. Requisitos, Seguridad y Tema Visual Dual

- **Modo Claro y Modo Oscuro (Día / Noche):**
  - En la barra superior (teléfonos) o barra lateral izquierda (tablets), toca el selector **Modo Claro / Modo Oscuro** (ícono de Sol/Luna).
  - La aplicación adapta automáticamente la paleta cromática (Papel cálido + Azul Marino en día; Azul Marino Profundo + Dorado en noche) y realiza una transición fotográfica entre imágenes diurnas y nocturnas de despachos y sedes judiciales.
  - La preferencia queda guardada en el dispositivo.
- **Autenticación, Privacidad y Sincronización en la Nube:**
  - Acceso profesional protegido mediante **Google Sign-In (Credential Manager + Firebase Auth)**.
  - Tus expedientes CSJ, historial de calculadoras jurídicas, perfil de plan e historial de chat con Lexia IA se sincronizan de forma privada y aislada por usuario en **Cloud Firestore**.
  - El **Anonimizador Local (Ley N° 7593/2025)** procesa textos exclusivamente en el dispositivo antes de copiarlos o compartirlos.
  - Las consultas al Asistente IA se autentican con **Firebase App Check**.

---

## 2. Descripción y Uso de Cada Módulo

### 2.1 Inicio (`Home`)
Panel ejecutivo principal del estudio jurídico:
- **Banner Principal:** Acceso directo en un toque a **Calculadoras** y **Asistente IA**.
- **Indicadores Rápidos:** Muestra el **Jornal Mínimo Vigente** (`Gs. 117.077`, Res. MTESS N° 670/2026), las **Salas CSJ** y el estándar de **Cifrado AES-256**.
- **Módulos Principales:** Tarjetas interactivas que enlazan a cada herramienta.
- **Manual de Funciones y Guía de Uso:** Tarjeta de acceso rápido para leer o compartir la guía dentro de la app.

---

### 2.2 Calculadoras Jurídicas (`Calculadoras`)
Incluye **7 pestañas especializadas** con teclado numérico dedicado, persistencia de resultados y botones **Guardar**, **Copiar** y **Compartir**:

1. **Honorarios (Ley N° 1376/88 mod. Ley N° 4590/12):**
   - *Entrada:* Monto del juicio en Guaraníes.
   - *Instancia:* `1ª Instancia` (5%–20%), `2ª / 3ª Instancia` (25%–35% de la 1ª) o `Juicio Ejecutivo` (Art. 36, 70% de la escala de 1ª).
   - *Modalidad:* Porcentaje (Art. 32), Jornales Mínimos (Arts. 44+) o Mixta.
   - *Salida:* Rango mínimo y máximo en Guaraníes, equivalente en jornales cuando aplique y cita normativa.

2. **Laboral (Código del Trabajo — Ley N° 213/93):**
   - *Entrada:* Salario mensual (Gs.), antigüedad en años e interruptor opcional **Incluir preaviso omitido (Art. 87)**.
   - *Cálculo:* Desglosa Indemnización por antigüedad (Art. 91), Vacaciones proporcionales (Art. 218), Aguinaldo proporcional (Art. 243) y días de preaviso legales (30, 45, 60 o 90 días según antigüedad).

3. **Intereses (Juicio Ejecutivo / Obligaciones Dinerarias):**
   - *Entrada:* Capital exigible (Gs.), tasa mensual (%) y días de mora.
   - *Salida:* Interés moratorio simple calculado (`capital × tasa × días/30`) y Total General.

4. **Multas MTESS (Decreto N° 1989/24):**
   - *Selección:* Gravedad de la infracción (`Leve`, `Media`, `Grave`) y Tamaño de empresa (`Pequeña`, `Mediana`, `Grande`).
   - *Salida:* Cantidad exacta de jornales mínimos y su monto en Guaraníes.

5. **Predicción Estratégica:**
   - *Uso:* Ajusta los tres deslizadores (`Solidez Legal`, `Prueba Documental`, `Precedentes CSJ`) entre 0% y 100%.
   - *Salida:* Probabilidad ponderada de éxito, rango probable y recomendación táctica.

6. **Anonimizador Local (Ley N° 7593/2025):**
   - *Uso:* Pega cualquier escrito, demanda o contrato con datos sensibles. El procesador local reemplaza automáticamente números de **RUC**, **Cédula de Identidad**, **Teléfonos paraguayos**, **Correos electrónicos**, **Sociedades (S.A., S.R.L., E.A.S.)** y **Nombres Propios** por etiquetas neutras (`[RUC]`, `[CÉDULA]`, `[TELÉFONO]`, `[CORREO]`, `[EMPRESA]`, `[NOMBRE]`).
   - *Botones:* `Limpiar`, `Ejemplo` y `Copiar texto anonimizado`.

7. **Historial:**
   - Almacena localmente cada liquidación guardada con su fecha y hora. Toca cualquier registro para copiarlo al portapapeles o usa el ícono de papelera para limpiar el historial.

---

### 2.3 Jurisprudencia CSJ + Análisis IA (`Jurisprudencia`)
- **Filtros y Búsqueda:** Filtra por sala (`Todas`, `Civil`, `Penal`, `Constitucional`) o busca por carátula, número de Acuerdo y Sentencia (`AS-...`), tema o artículos citados.
- **Análisis IA en Tiempo Real:** Toca **Analizar IA** en cualquier fallo para recibir en streaming su *ratio decidendi*, argumentos aplicables en juicio y formato de cita forense.
- **Investigación Semántica IA:** Al escribir cualquier consulta en el buscador aparece el botón **Investigación Semántica IA** para consultar criterios doctrinales paraguayos sobre ese tema.
- **Acciones Adicionales:** Copia la cita completa al portapapeles o abre directamente `https://www.csj.gov.py/jurisprudencia/`.

---

### 2.4 Generador y Revisor IA de Contratos (`Contratos`)
Modelos normalizados bajo el **Código Civil Paraguayo (Ley N° 1183/85)** y **Código del Trabajo (Ley N° 213/93)**:
- **Modelos incluidos:**
  1. Contrato de Locación de Inmueble Urbano.
  2. Contrato Individual de Trabajo (Plazo Indefinido).
  3. Contrato de Prestación de Servicios Profesionales.
- **Método de uso:**
  1. Toca **Personalizar y Ver Minuta** en el modelo deseado.
  2. Edita en los campos superiores los datos reales (Locador, C.I./RUC, Dirección, Canon, Plazo, Empleador, Salario, etc.); la minuta se redacta en tiempo real.
  3. Usa **Copiar** o **Exportar** para enviar el contrato completo por WhatsApp, correo o procesador de textos.
  4. Pulsa **Revisar Cláusulas con Lexia IA** para auditar el documento en tiempo real y detectar vacíos, riesgos o mejoras legales recomendadas.

---

### 2.5 Asistente Jurídico IA • Lexia (`Asistente`)
Chat conversacional multi-turno especializado en derecho paraguayo:
- **Consultas en Tiempo Real:** Escribe cualquier pregunta (ej. plazos procesales CPC, cálculo de honorarios, redacción de telegramas o recursos, prescripción civil) o toca un chip de consulta rápida.
- **Respuesta en Streaming:** Las respuestas se muestran palabra por palabra a medida que el modelo analiza la normativa paraguaya.
- **Memoria y Copia:** El historial de conversación persiste automáticamente en tu dispositivo; puedes copiar cualquier respuesta o iniciar una nueva conversación desde el ícono superior derecho.

---

### 2.6 Vigilancia de Expedientes CSJ (`Vigilancia`)
- **Alta de Causas:** Ingresa **N° de Expediente / Año**, **Carátula** y opcionalmente el **Juzgado / Secretaría**, luego toca **Monitorear Expediente**.
- **Gestión Persistente:** Todas las causas quedan guardadas localmente. En cada tarjeta puedes:
  - Tocar **Actualizar** (ícono circular) para registrar un nuevo control con fecha y hora.
  - Tocar **Eliminar** (ícono papelera) para retirar una causa cerrada.
  - Tocar **CSJ Gestión** para abrir directamente `https://www.csj.gov.py/gestion/`.

---

### 2.7 Fuentes Oficiales y Planes (`Fuentes` y `Precios`)
- **Fuentes Oficiales:** Directorio interactivo con enlaces directos y copiado de URL hacia **BACN**, **Poder Judicial**, **CSJ Gestión**, **CSJ Jurisprudencia** y **CSJ Legislación**.
- **Planes y Suscripciones:** Permite alternar y guardar el perfil activo entre **Plan Explorar (Gs. 0/mes)** y **Plan Profesional Pro (Gs. 150.000/mes)**.

---

## 3. Aviso Legal
Los cálculos, minutas contractuales y análisis generados por inteligencia artificial constituyen herramientas de apoyo técnico y orientación jurídica. Deben ser validados por el profesional abogado patrocinante según las circunstancias concretas de cada causa y los textos auténticos publicados en BACN y el Poder Judicial del Paraguay.
