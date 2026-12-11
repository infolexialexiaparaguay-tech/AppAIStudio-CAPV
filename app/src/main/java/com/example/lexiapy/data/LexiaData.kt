package com.example.lexiapy.data

data class OfficialSource(
    val name: String,
    val url: String,
    val desc: String,
    val uses: String
)

data class LexModule(
    val id: Int,
    val code: String,
    val title: String,
    val short: String,
    val legal: String,
    val sourceIndex: Int,
    val functions: List<String>
)

data class Fallo(
    val id: String,
    val tribunal: String,
    val autos: String,
    val fecha: String,
    val resumen: String,
    val sala: String,
    val articulosRelacionados: String = "Art. 256 CN · CPC Paraguay",
    val portalUrl: String = "https://www.csj.gov.py/jurisprudencia/"
)

data class ContratoField(
    val key: String,
    val label: String,
    val defaultValue: String
)

data class ContratoTemplate(
    val id: String,
    val titulo: String,
    val categoria: String,
    val descripcion: String,
    val contenido: String,
    val fields: List<ContratoField>
) {
    fun render(values: Map<String, String>): String {
        var result = contenido
        fields.forEach { field ->
            val replacement = values[field.key]?.takeIf { it.isNotBlank() } ?: "[${field.key}]"
            result = result.replace("[${field.key}]", replacement)
        }
        return result
    }
}

object LexiaData {
    val SOURCES = listOf(
        OfficialSource(
            name = "BACN — Leyes Paraguayas",
            url = "https://www.bacn.gov.py/leyes-paraguayas",
            desc = "Base de leyes desde 1869, Constitución Nacional y Códigos. Se consulta texto vigente, historia y concordancias.",
            uses = "Honorarios, Legislación, Contratos, Ejecutivos"
        ),
        OfficialSource(
            name = "Poder Judicial",
            url = "https://www.pj.gov.py/",
            desc = "Portal institucional del Poder Judicial del Paraguay. Información, servicios y acceso a sistemas.",
            uses = "Todos los Módulos"
        ),
        OfficialSource(
            name = "CSJ Gestión",
            url = "https://www.csj.gov.py/gestion/",
            desc = "Sistema de Gestión Jurisdiccional. Ingreso con usuario y clave para abogados matriculados. Seguimiento de expedientes.",
            uses = "Vigilancia, Litigios, Gestión"
        ),
        OfficialSource(
            name = "CSJ Jurisprudencia",
            url = "https://www.csj.gov.py/jurisprudencia/",
            desc = "Base de Jurisprudencia CSJ desde 1995. Salas Civil, Penal y Constitucional. Acceso libre y gratuito.",
            uses = "Jurisprudencia, Predicción, Revisión"
        ),
        OfficialSource(
            name = "CSJ Legislación",
            url = "https://www.csj.gov.py/legislacion/",
            desc = "Base de Legislación Paraguaya. Leyes y decretos desde 1869, con búsqueda por número y materia.",
            uses = "Honorarios, Compliance, Contratos"
        )
    )

    val MODULES = listOf(
        LexModule(
            id = 1,
            code = "LEX IA Honorarios",
            title = "Honorarios",
            short = "Verificador, cotizador y calculadora judicial con Ley 1376/88.",
            legal = "Ley N° 1376/88, mod. Ley N° 4590/12 — Arts. 25, 32, 33, 44 y sgtes. Jornal Gs. 117.077, Res. MTESS N° 670/2026.",
            sourceIndex = 0,
            functions = listOf(
                "Verificador extrajudicial",
                "Cotizador para abogados",
                "Calculadora judicial — 88+ actuaciones",
                "Tres modalidades: porcentaje Art. 32, jornales Arts. 44+, mixta",
                "Cálculo por instancia con reducciones",
                "Liquidación laboral y horas extras",
                "Historial de cálculos y exportación"
            )
        ),
        LexModule(
            id = 2,
            code = "LEX IA Jurisprudencia",
            title = "Jurisprudencia",
            short = "Búsqueda exacta y análisis IA sobre fallos de la CSJ, con fuente trazable.",
            legal = "CSJ Jurisprudencia desde 1995. Salas Civil, Penal y Constitucional.",
            sourceIndex = 3,
            functions = listOf(
                "Búsqueda semántica con Lexia IA",
                "Búsqueda por N° de A. y S.",
                "Filtros por sala Civil, Penal y Constitucional",
                "Análisis de ratio decidendi con IA",
                "Enlace directo al portal oficial CSJ"
            )
        ),
        LexModule(
            id = 3,
            code = "LEX IA Vigilancia",
            title = "Vigilancia",
            short = "Monitoreo de expedientes CSJ sincronizado en la nube, control diario y enlace oficial.",
            legal = "Acordada CSJ N° 1798/25 — usuario único. Ley N° 7593/2025.",
            sourceIndex = 2,
            functions = listOf(
                "Alta y seguimiento persistente de expedientes",
                "Control de juzgado, carátula y último proveído",
                "Actualización de estado en tiempo real",
                "Acceso directo a CSJ Gestión Jurisdiccional"
            )
        ),
        LexModule(
            id = 4,
            code = "LEX IA Contratos",
            title = "Contratos",
            short = "Generador interactivo y revisor IA de contratos adaptados al derecho paraguayo.",
            legal = "Código Civil Paraguayo — Ley N° 1183/1985 y Código del Trabajo Ley 213/93.",
            sourceIndex = 0,
            functions = listOf(
                "Generador interactivo de alquiler, trabajo y servicios",
                "Completado de partes, montos y plazos en tiempo real",
                "Revisor IA de cláusulas abusivas y vacíos legales",
                "Copia y exportación directa del texto completo"
            )
        ),
        LexModule(
            id = 5,
            code = "LEX IA Asistente",
            title = "Asistente IA",
            short = "Chat legal especializado en tiempo real con doctrina y legislación paraguaya.",
            legal = "Motor Gemini seguro vía Firebase AI Logic con App Check.",
            sourceIndex = 1,
            functions = listOf(
                "Consulta conversacional en tiempo real",
                "Redacción de escritos judiciales preliminares",
                "Análisis de riesgos procesales y plazos CPC",
                "Historial de consultas sincronizado en tu cuenta"
            )
        ),
        LexModule(
            id = 6,
            code = "LEX IA Calculadoras",
            title = "Calculadoras",
            short = "Liquidación laboral detallada, intereses ejecutivos, multas MTESS, predicción y anonimizador.",
            legal = "Código del Trabajo — Ley N° 213/93, Decreto 1989/24 y Ley N° 7593/2025.",
            sourceIndex = 0,
            functions = listOf(
                "Liquidación de indemnización, preaviso y aguinaldo",
                "Intereses moratorios judiciales",
                "Multas MTESS (Decreto 1989/24)",
                "Simulador de probabilidades de éxito",
                "Anonimizador local de datos sensibles"
            )
        )
    )

    val FALLOS = listOf(
        Fallo(
            id = "AS-2025-142",
            tribunal = "Sala Civil y Comercial de la Corte Suprema de Justicia",
            autos = "Banco Continental S.A. c/ Juan Pérez s/ Cobro de Guaraníes",
            fecha = "14 de Noviembre de 2025",
            resumen = "Se establece doctrina sobre la exigibilidad de intereses pactados en contratos de mutuo con tasa variable y la carga de la prueba en obligaciones dinerarias conforme al Código Civil.",
            sala = "Civil",
            articulosRelacionados = "Arts. 475 y 1292 Código Civil · Art. 249 CPC"
        ),
        Fallo(
            id = "AS-2025-089",
            tribunal = "Sala Penal de la Corte Suprema de Justicia",
            autos = "Ministerio Público c/ María González s/ Estafa",
            fecha = "22 de Agosto de 2025",
            resumen = "Criterio sobre la existencia de engaño típico y dolo antecedente en negocios civiles, reiterando la improcedencia de la vía penal cuando media mero incumplimiento contractual.",
            sala = "Penal",
            articulosRelacionados = "Art. 187 Código Penal · Art. 17 inc. 2 CN"
        ),
        Fallo(
            id = "AS-2024-512",
            tribunal = "Sala Constitucional de la Corte Suprema de Justicia",
            autos = "Empresa Constructora del Este S.A. c/ Municipalidad de Asunción s/ Inconstitucionalidad",
            fecha = "05 de Diciembre de 2024",
            resumen = "Declaración de inconstitucionalidad respecto de liquidaciones duplicadas sobre patente comercial e impuesto a la construcción por vulnerar el principio de legalidad tributaria y no confiscatoriedad.",
            sala = "Constitucional",
            articulosRelacionados = "Arts. 44, 179 y 181 Constitución Nacional"
        ),
        Fallo(
            id = "AS-2025-318",
            tribunal = "Sala Civil y Comercial de la Corte Suprema de Justicia",
            autos = "Carlos Benítez c/ Logística Sur S.R.L. s/ Despido Injustificado",
            fecha = "19 de Septiembre de 2025",
            resumen = "Reiteración de criterio sobre inversión de la carga de la prueba respecto a la justa causa invocada por el empleador y el cálculo de preaviso e indemnización del Art. 91 del Código del Trabajo.",
            sala = "Civil",
            articulosRelacionados = "Arts. 81, 87 y 91 Código del Trabajo (Ley 213/93)"
        )
    )

    val CONTRATOS = listOf(
        ContratoTemplate(
            id = "c1",
            titulo = "Contrato de Locación de Inmueble Urbano",
            categoria = "Inmobiliario",
            descripcion = "Contrato de alquiler para vivienda u oficina conforme al Libro III del Código Civil Paraguayo (Arts. 803 y sgtes.).",
            fields = listOf(
                ContratoField("ARRENDADOR", "Locador / Propietario", "Carlos Mendoza"),
                ContratoField("CI_ARRENDADOR", "C.I. / RUC Locador", "1.450.320"),
                ContratoField("ARRENDATARIO", "Locatario / Inquilino", "Sofía Benítez"),
                ContratoField("CI_ARRENDATARIO", "C.I. / RUC Locatario", "3.890.114"),
                ContratoField("INMUEBLE", "Dirección y Finca / Padrón", "Avda. España N° 1240, Asunción"),
                ContratoField("CANON", "Canon mensual (Gs.)", "Gs. 3.500.000"),
                ContratoField("PLAZO", "Plazo (meses)", "12 meses")
            ),
            contenido = """
CONTRATO DE LOCACIÓN DE INMUEBLE URBANO

En la ciudad de Asunción, República del Paraguay, entre [ARRENDADOR], con C.I./RUC N° [CI_ARRENDADOR], en adelante EL LOCADOR, y [ARRENDATARIO], con C.I./RUC N° [CI_ARRENDATARIO], en adelante EL LOCATARIO, convienen celebrar el presente Contrato de Locación sujeto al Código Civil Paraguayo (Ley N° 1183/85, Arts. 803 y concordantes):

PRIMERA (Objeto): EL LOCADOR cede en locación a EL LOCATARIO el inmueble ubicado en [INMUEBLE], en perfecto estado de conservación, para uso exclusivo habitacional/oficina, quedando prohibida la sublocación total o parcial sin autorización previa por escrito.

SEGUNDA (Plazo): El plazo de vigencia será de [PLAZO], contados a partir de la suscripción del presente instrumento.

TERCERA (Canon y Forma de Pago): El canon locativo mensual se fija en la suma de [CANON], pagaderos por adelantado del 1 al 5 de cada mes. La mora se producirá de pleno derecho conforme al Art. 424 del Código Civil.

CUARTA (Servicios y Mejoras): Serán a cargo de EL LOCATARIO los consumos de energía eléctrica (ANDE), agua corriente (ESSAP) y tasas municipales ordinarias durante la ocupación. Toda mejora requerirá venia escrita de EL LOCADOR.

QUINTA (Rescisión y Desalojo): La falta de pago de dos (2) mensualidades consecutivas facultará a EL LOCADOR a exigir la resolución del contrato y promover juicio de desalojo conforme al Art. 621 y sgtes. del Código Procesal Civil.

SEXTA (Jurisdicción): Para cualquier divergencia judicial, las partes se someten a la jurisdicción de los Juzgados y Tribunales de la Capital de la República del Paraguay, constituyendo domicilios especiales en los mencionados en el encabezado.

En prueba de conformidad, se firman dos ejemplares de un mismo tenor y a un solo efecto.
            """.trimIndent()
        ),
        ContratoTemplate(
            id = "c2",
            titulo = "Contrato Individual de Trabajo (Plazo Indefinido)",
            categoria = "Laboral",
            descripcion = "Contrato ajustado al Código del Trabajo (Ley N° 213/93) con estipulaciones de jornada, salario y seguridad social IPS.",
            fields = listOf(
                ContratoField("EMPRESA", "Razón Social / Empleador", "Estudio Corporativo del Sur S.A."),
                ContratoField("RUC_EMPRESA", "RUC Empleador", "80045678-9"),
                ContratoField("TRABAJADOR", "Nombre del Trabajador", "Marcos Villalba"),
                ContratoField("CI_TRABAJADOR", "C.I. Trabajador", "4.120.990"),
                ContratoField("CARGO", "Cargo / Funciones", "Asistente Administrativo Legal"),
                ContratoField("SALARIO", "Salario mensual (Gs.)", "Gs. 3.200.000"),
                ContratoField("JORNADA", "Jornada ordinaria", "Lunes a Viernes de 08:00 a 17:00 hs")
            ),
            contenido = """
CONTRATO INDIVIDUAL DE TRABAJO POR TIEMPO INDEFINIDO

En la República del Paraguay, entre la firma [EMPRESA], con RUC N° [RUC_EMPRESA], en adelante EL EMPLEADOR, y [TRABAJADOR], con C.I. N° [CI_TRABAJADOR], en adelante EL TRABAJADOR, acuerdan celebrar el presente Contrato Individual de Trabajo regido por la Ley N° 213/93 (Código del Trabajo):

PRIMERA (Cargo y Funciones): EL TRABAJADOR prestará servicios bajo subordinación y dependencia desempeñando el cargo de [CARGO], ejecutando sus tareas con diligencia, lealtad y confidencialidad profesional.

SEGUNDA (Jornada de Trabajo): La jornada ordinaria se desarrollará en el horario de [JORNADA], respetando las pausas legales y los límites establecidos en los Arts. 193 y concordantes del Código del Trabajo.

TERCERA (Remuneración): EL EMPLEADOR abonará en concepto de salario mensual la suma de [SALARIO], pagadera en moneda de curso legal dentro de los plazos legales, practicándose los descuentos obligatorios de Seguridad Social (IPS) conforme a ley.

CUARTA (Período de Prueba): Se establece el período de prueba legal conforme al Art. 58 del Código del Trabajo según la calificación del puesto, dentro del cual cualquiera de las partes podrá dar por terminado el vínculo sin responsabilidad indemnizatoria.

QUINTA (Confidencialidad y Datos): EL TRABAJADOR se obliga a guardar estricta reserva respecto a documentos, clientes e información interna durante y después de la relación laboral (Ley N° 7593/2025).

SEXTA (Jurisdicción): Para controversias derivadas de este contrato, serán competentes los Juzgados de Primera Instancia en lo Laboral de la circunscripción correspondiente.

Se firman dos ejemplares de un mismo tenor en cumplimiento del Art. 43 del Código del Trabajo.
            """.trimIndent()
        ),
        ContratoTemplate(
            id = "c3",
            titulo = "Contrato de Prestación de Servicios Profesionales",
            categoria = "Civil / Comercial",
            descripcion = "Contrato civil de locación de servicios (Art. 845 Código Civil) para consultores, abogados y asesores independientes.",
            fields = listOf(
                ContratoField("COMITENTE", "Comitente / Cliente", "Importadora Guaraní S.R.L."),
                ContratoField("RUC_COMITENTE", "C.I. / RUC Comitente", "80099112-3"),
                ContratoField("PROFESIONAL", "Profesional / Prestador", "Dra. Andrea Caballero"),
                ContratoField("MATRICULA", "C.I. / Matrícula CSJ", "C.I. 2.765.432 · Mat. 18.420"),
                ContratoField("OBJETO", "Alcance del servicio", "Asesoramiento corporativo, revisión contractual y dictámenes legales mensuales"),
                ContratoField("HONORARIOS", "Honorarios pactados", "Gs. 4.500.000 mensuales más IVA")
            ),
            contenido = """
CONTRATO DE PRESTACIÓN DE SERVICIOS PROFESIONALES

Entre [COMITENTE], con RUC/C.I. N° [RUC_COMITENTE], en adelante EL COMITENTE, y [PROFESIONAL], identificado con [MATRICULA], en adelante EL PROFESIONAL, celebran el presente Contrato de Locación de Servicios regulado por los Arts. 845 y siguientes del Código Civil Paraguayo:

PRIMERA (Objeto y Alcance): EL PROFESIONAL prestará de manera autónoma e independiente los servicios consistentes en: [OBJETO].

SEGUNDA (Independencia Técnica y Jurídica): Las partes dejan expresa constancia de que no existe relación de subordinación o dependencia laboral ni sujeción a horario fijo, actuando EL PROFESIONAL con autonomía técnica y facturación tributaria vigente (DNIT).

TERCERA (Honorarios y Facturación): Por los servicios prestados, EL COMITENTE abonará la suma de [HONORARIOS], contra entrega de la factura legal correspondiente dentro de los cinco (5) días hábiles de su presentación.

CUARTA (Secreto Profesional): EL PROFESIONAL guardará absoluta reserva sobre toda documentación e información estratégica proporcionada por EL COMITENTE.

QUINTA (Rescisión Anticipada): Cualquiera de las partes podrá rescindir el contrato mediante notificación fehaciente con al menos quince (15) días de antelación, liquidándose los honorarios devengados hasta la fecha efectiva de cese.

SEXTA (Jurisdicción): Las partes constituyen domicilios especiales y se someten a la competencia ordinaria de los Juzgados en lo Civil y Comercial de la República del Paraguay.
            """.trimIndent()
        )
    )
}
