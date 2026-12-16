package com.example.doki_doki.model

import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

object DatosIniciales : RoomDatabase.Callback() {

    // esto se ejecuta cuando se crea la base de datos por primera vez
    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        cargarDatosSemilla(db)
    }

    // al abrir la base de datos (también después de recrear tablas por cambio de versión)
    // asegura que los datos iniciales estén cargados cuando las tablas ya existen
    override fun onOpen(db: SupportSQLiteDatabase) {
        super.onOpen(db)
        cargarDatosSemilla(db)
    }

    private fun cargarDatosSemilla(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            INSERT OR IGNORE INTO usuarios (id, nombre, correo, contrasenaHash)
            VALUES (1, 'Usuario Demo', 'demo@cenamad.cl',
                    'b22f213ec710f0b0e86297d10279d69171f50f01a04edf40f472a563e7ad8576')
            """.trimIndent()
        )

        // investigadores repartidos en las 3 líneas de investigación de CENAMAD
        db.execSQL(
            """
            INSERT OR IGNORE INTO investigadores (id, nombre, linea, area, descripcion, correo) VALUES
            (1, 'Camila Rojas Fuentes', 'Construcción en madera', 'Ingeniería estructural',
                'Estudia el comportamiento sísmico de edificios de mediana altura construidos en madera CLT.', 'camila.rojas@cenamad.cl'),
            (2, 'Matías Herrera Soto', 'Construcción en madera', 'Arquitectura',
                'Diseña sistemas de vivienda industrializada en madera para zonas urbanas y déficit habitacional.', 'matias.herrera@cenamad.cl'),
            (3, 'Valentina Muñoz Pino', 'Construcción en madera', 'Eficiencia energética',
                'Investiga el aislamiento térmico, envolventes higrotérmicas y el confort en viviendas de madera.', 'valentina.munoz@cenamad.cl'),
            (4, 'Javier Contreras Lagos', 'Biomateriales', 'Química de la madera',
                'Desarrolla adhesivos libres de formaldehído y recubrimientos naturales a partir de taninos y lignina.', 'javier.contreras@cenamad.cl'),
            (5, 'Fernanda Silva Ortiz', 'Biomateriales', 'Nanocelulosa',
                'Trabaja en biopolímeros a partir de celulosa fibrilada para fabricar envases activos biodegradables.', 'fernanda.silva@cenamad.cl'),
            (6, 'Nicolás Vergara Díaz', 'Biomateriales', 'Bioenergía',
                'Estudia la valorización de biomasa y residuos forestales para pellets de alta densidad energética.', 'nicolas.vergara@cenamad.cl'),
            (7, 'Antonia Reyes Campos', 'Bosques y sustentabilidad', 'Manejo forestal',
                'Analiza prácticas de silvicultura adaptativa al cambio climático y restauración en el centro sur de Chile.', 'antonia.reyes@cenamad.cl'),
            (8, 'Sebastián Morales Vidal', 'Bosques y sustentabilidad', 'Huella de carbono',
                'Modela el ciclo de vida (ACV) y el carbono biogénico almacenado en edificaciones en madera.', 'sebastian.morales@cenamad.cl')
            """.trimIndent()
        )

        // proyectos de investigación con porcentaje de avance y código ANID Basal
        db.execSQL(
            """
            INSERT OR IGNORE INTO proyectos (id, titulo, descripcion, linea, anio, estado, avance, codigoAnid) VALUES
            (1, 'Edificios de madera resistentes a sismos',
                'Ensayos a escala real en mesa vibradora de muros CLT y conectores disipadores para edificios de hasta 8 pisos.',
                'Construcción en madera', 2025, 'En curso', 75, 'ANID-FB210015-C1'),
            (2, 'Vivienda social industrializada',
                'Prototipo modular de vivienda social prefabricada en madera certificada, reduciendo en 45% los tiempos de montaje en obra.',
                'Construcción en madera', 2023, 'Finalizado', 100, 'ANID-FB210015-C2'),
            (3, 'Adhesivos naturales para tableros',
                'Reemplazo de resinas sintéticas derivadas del petróleo por bioadhesivos de lignina y corteza de pino radiata.',
                'Biomateriales', 2025, 'En curso', 65, 'ANID-FB210015-B1'),
            (4, 'Envases biodegradables de nanocelulosa',
                'Desarrollo de películas barrera al oxígeno para exportación frutícola que se biodegradan en compostaje en 90 días.',
                'Biomateriales', 2024, 'Finalizado', 100, 'ANID-FB210015-B2'),
            (5, 'Plantaciones sostenibles y biodiversidad',
                'Monitoreo satelital y en parcelas permanentes del efecto de corredores biológicos sobre flora nativa y recursos hídricos.',
                'Bosques y sustentabilidad', 2024, 'En curso', 80, 'ANID-FB210015-S1'),
            (6, 'Carbono almacenado en la construcción',
                'Metodología nacional de Análisis de Ciclo de Vida (ACV) para cuantificar carbono capturado en viviendas de madera vs hormigón.',
                'Bosques y sustentabilidad', 2025, 'En curso', 55, 'ANID-FB210015-S2')
            """.trimIndent()
        )

        // quien participa en cada proyecto (investigadorId, proyectoId)
        db.execSQL(
            """
            INSERT OR IGNORE INTO investigador_proyecto (investigadorId, proyectoId) VALUES
            (1, 1), (2, 1),
            (2, 2), (3, 2),
            (4, 3), (5, 3),
            (5, 4), (6, 4),
            (7, 5), (8, 5),
            (8, 6), (1, 6), (3, 6), (6, 6)
            """.trimIndent()
        )

        // publicaciones científicas indexadas del centro
        db.execSQL(
            """
            INSERT OR IGNORE INTO publicaciones (id, titulo, autores, revista, indexacion, anio, linea, doi, resumen) VALUES
            (1, 'Desempeño sísmico de muros CLT con disipadores metálicos en zonas de alta sismicidad',
                'Camila Rojas Fuentes, Matías Herrera Soto',
                'Engineering Structures', 'WoS Q1', 2025, 'Construcción en madera',
                '10.1016/j.engstruct.2025.11842',
                'Se evalúa experimentalmente la deriva entre pisos y disipación de energía en paneles contralaminados chilenos sometidos a registros sísmicos severos.'),
            (2, 'Bioadhesivos fenólicos basados en taninos de corteza de Pinus radiata para tableros estructurales',
                'Javier Contreras Lagos, Fernanda Silva Ortiz',
                'Industrial Crops and Products', 'WoS Q1', 2024, 'Biomateriales',
                '10.1016/j.indcrop.2024.11903',
                'Formulación libre de formaldehído con resistencia a la tracción húmeda equivalente a resinas comerciales para contrachapados.'),
            (3, 'Películas activas de nanocelulosa fibrilada con extractos antioxidantes para conservación de berries',
                'Fernanda Silva Ortiz, Nicolás Vergara Díaz',
                'Carbohydrate Polymers', 'WoS Q1', 2024, 'Biomateriales',
                '10.1016/j.carbpol.2024.12210',
                'Los recubrimientos desarrollados extienden en 8 días la vida útil postcosecha reduciendo el uso de plásticos de un solo uso.'),
            (4, 'Balance de carbono biogénico en vivienda social industrializada en madera en el centro-sur de Chile',
                'Sebastián Morales Vidal, Valentina Muñoz Pino, Camila Rojas Fuentes',
                'Building and Environment', 'WoS Q1', 2025, 'Bosques y sustentabilidad',
                '10.1016/j.buildenv.2025.11198',
                'Comparación de huella de carbono de cuna a tumba entre vivienda social en madera industrializada y albañilería/hormigón tradicional.'),
            (5, 'Manejo silvícola adaptativo y retención hídrica en microcuencas forestales del Biobío',
                'Antonia Reyes Campos, Sebastián Morales Vidal',
                'Forest Ecology and Management', 'WoS Q1', 2024, 'Bosques y sustentabilidad',
                '10.1016/j.foreco.2024.12177',
                'Resultados de 3 años de monitoreo en terreno demostrando mejoras del 22% en infiltración hídrica mediante franjas de bosque nativo.'),
            (6, 'Confort higrotérmico y demanda energética anual en envolventes prefabricadas de madera',
                'Valentina Muñoz Pino, Matías Herrera Soto',
                'Energy and Buildings', 'Scopus Q1', 2023, 'Construcción en madera',
                '10.1016/j.enbuild.2023.11354',
                'Simulación dinámica y mediciones en viviendas piloto que evidencian ahorros del 38% en calefacción invernal.')
            """.trimIndent()
        )

        // cartera de transferencia tecnológica con nivel TRL (1 a 9) y aliados industriales/públicos
        db.execSQL(
            """
            INSERT OR IGNORE INTO transferencias (id, nombre, tipo, linea, nivelTrl, aliadoIndustrial, estado, impacto) VALUES
            (1, 'Sistema modular de vivienda social en madera tipo industrializada',
                'Licencia y Estándar Técnico', 'Construcción en madera', 9, 'MINVU / Constructoras Regionales',
                'Transferida',
                'Homologado para proyectos DS49, permitiendo montar viviendas definitivas certificadas en menos de 15 días en obra.'),
            (2, 'Conector sísmico disipador para edificaciones CLT de mediana altura',
                'Patente de Invención', 'Construcción en madera', 7, 'Consorcio Maderero Estructural',
                'En validación industrial',
                'Reduce daños estructurales post-sismo y facilita la reparación rápida mediante piezas reemplazables.'),
            (3, 'Resina bio-basada libre de formaldehído para tableros contrachapados',
                'Patente y Piloto Industrial', 'Biomateriales', 6, 'Plantas de Tableros Región del Biobío',
                'Piloto industrial',
                'Sustituye hasta un 70% de fenol petroquímico utilizando subproductos de descortezado local.'),
            (4, 'Film biodegradable de nanocelulosa para embalaje agroexportador',
                'Licencia Tecnológica', 'Biomateriales', 7, 'Asociación de Exportadores Frutícolas',
                'Patente en trámite',
                'Reemplaza plásticos convencionales en cajas de exportación cumpliendo normativas europeas de economía circular.'),
            (5, 'Protocolo digital de monitoreo de carbono y biodiversidad predial',
                'Transferencia Público-Privada', 'Bosques y sustentabilidad', 8, 'CORMA / Pequeños Propietarios Forestales',
                'Transferida',
                'Adoptado por más de 40 predios de PYMEs forestales para certificar manejo sustentable y captura de carbono.')
            """.trimIndent()
        )

        // ejemplos iniciales en la bitácora de terreno para mostrar el uso móvil en obra y bosque
        db.execSQL(
            """
            INSERT OR IGNORE INTO registros_terreno (id, titulo, proyectoTitulo, linea, ubicacion, observacion, fotoRuta, fecha, autorCorreo) VALUES
            (1, 'Ensayo cíclico muro CLT M-04',
                'Edificios de madera resistentes a sismos', 'Construcción en madera',
                'Lab. Estructural San Joaquín (-33.4985, -70.6152)',
                'Sin desprendimiento en conectores angulares tras deriva del 2.5%. Humedad de la madera medida en 11.4%.',
                NULL, '10/12/2026 11:30', 'camila.rojas@cenamad.cl'),
            (2, 'Muestreo parcela permanente P-12',
                'Plantaciones sostenibles y biodiversidad', 'Bosques y sustentabilidad',
                'Estación Biobío Sur (-37.1450, -72.8120)',
                'Alta regeneración de especies nativas en quebrada y humedad de suelo 18% superior al sector control.',
                NULL, '11/12/2026 16:15', 'antonia.reyes@cenamad.cl')
            """.trimIndent()
        )
    }
}

// el usuario de prueba es demo@cenamad.cl / Demo1234 (INICIO DE SESION)
