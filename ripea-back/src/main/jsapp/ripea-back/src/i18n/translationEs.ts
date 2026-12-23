const translationEs = {
    common: {
        persona: {
            usuari: "Usuario",
            personaFisica: "Persona física",
            personaJuridica: "Persona jurídica",
            administracio: "Administración",
            representant: "Representante",
            rol: "Rol",
        },
        close: "Cerrar",
        cancel: "Cancela",
        copy: "Copia",
        copyToClipboard: "Copiado al portapapeles",
        create: "Crear",
        update: "Modificar",
        actualize: "Actualiza",
        save: "Guarda",
        delete: "Elimina",
        accepta: "Acepta",
        rebutja: "Rechaza",
        action: "Acciones",
        expand: "Expande",
        contract: "Contrae",
        download: "Descarga",
        send: "Envia",
        detail: "Detalles",
        refresh: "Refresca",
        clear: "Limpia",
        back: "Vuelve",
        search: "Buscar",
        options: "Opciones",
        select: {
            all: "Selecciona todo",
            clear: "Limpia la selección",
        },
        import: "Importar",
        export: "Exportar",
        consult: "Consulta",
        filter: "Filtra",
        filterCount_one: "{{num}} filtro aplicado",
        filterCount_other: "{{num}} filtros aplicados",
        processing: "Procesando...",
        auditoria: {
            create: "Creado el {{createdDate}} por '{{createdBy}}'.",
            update: "Modificado el {{lastModifiedDate}} por '{{lastModifiedBy}}'.",
        },
        nouPermis: "Nuevo permiso",
        permisos: "Permisos",
        validacions: "Validaciones",
        advancedSearch: "Búsqueda avanzada",
        advancedSearchOpen: "Avanzado",
        advancedSearchClose: "Básico",
        error: {
            status: "Código de error",
            title: "Título",
            message: "Mensaje",
        },
        dragdrop: "Reordena el contenido",
        sessio: {
            caducada: "La sesión ha caducado",
            iniciar: "Volver a entrar",
        },
        avisExpedientsRestants_1: "y 1 expediente más.",
        avisExpedientsRestants_n: "y {{num}} expedientes más.",
        avisos: {
            mostra: "Muestra el detalle del aviso",
            amaga: "Oculta el detalle del aviso",
            tanca: "Minimiza el aviso",
            nivell: {
                INFO: "Información",
                WARNING: "Advertencia",
                ERROR: "Error",
            },
            chip: "{{nivell}}: {{count}}",
            chipRestaura: "Muestra los avisos de nivel «{{nivell}}» que has minimizado",
            chipBuit: "Ningún aviso de nivel «{{nivell}}»",
        },
    },
    calendar: {
        prevHint: "Periodo anterior",
        nextHint: "Periodo siguiente",
        todayHint: "Hoy",
        viewHint: "Vista: $0",
        viewChangeHint: "Cambiar la vista",
        closeHint: "Cerrar",
        eventsHint: "Eventos",
        timedText: "Con hora",
        navLinkHint: "Ir a $0",
        moreLinkHint: "+$0 más: mostrar los eventos",
    },
    buttons: {
        answerRequired: {
            accept: 'Acepta',
            cancel: 'Cancela',
        },
        confirm: {
            accept: 'Acepta',
            cancel: 'Cancela',
        },
        form: {
            save: 'Guarda',
            cancel: 'Cancela',
        },
        action: {
            exec: 'Ejecuta',
            cancel: 'Cancela',
        },
        report: {
            generate: 'Genera',
            cancel: 'Cancela',
        },
        misc: {
            close: 'Cierra',
            retry: 'Reintenta',
        },
    },
    enum: {
        configType: {
            INTERFACES: {
                JSP: "Clásica",
                REACT: "Moderna",
            },
        },
        rol: {
            IPA_SUPER: "Superusuario",
            IPA_ADMIN: "Administrador de entidad",
            IPA_ADMIN_LECTURA: "Administrador (lectura)",
            IPA_DISSENY: "Diseñador de Órgano gestor",
            IPA_ORGAN_ADMIN: "Administrador de Órgano gestor",
            IPA_REVISIO: "Revisor de procedimientos",
            tothom: "Usuario",
        },
        siNO: {
            true: "Si",
            false: "No",
        },
        estat: {
            TANCAT: "Cerrado",
            OBERT: "Abierto",
            ENVIAT: "Enviado",
            PAUSAT: "Pausado",
            INICIAT: "Iniciado",
            FIRMAT: "Firmado",
            REBUTJAT: "Rechazado",
            PARCIAL: "Parcial",
        },
        estatNotificacio: {
            ENVIADA: "Enviada",
            ENVIADA_AMB_ERRORS: "Enviada con errores",
            FINALITZADA: "Finalizada",
            FINALITZADA_AMB_ERRORS: "Finalizada con errores",
            PENDENT: "Pendiente",
            PROCESSADA: "Procesada",
            REGISTRADA: "Registrada",
        },
        registreEstat: {
            OFICI_SIR: "Oficio SIR",
            OFICI_ACCEPTAT: "Oficio aceptado",
            REBUTJAT: "Rechazada SIR",
        },
        tascaEstat: {
            PENDENT: "Pendiente",
            INICIADA: "Iniciada",
            FINALITZADA: "Finalizada",
            CANCELLADA: "Cancelada",
            REBUTJADA: "Rechazada",
            AGAFADA: "Asignada",
        },
        origen: {
            O0: "Ciudadano",
            O1: "Administración",
        },
        estatElaboracio: {
            EE01: "Original",
            EE02: "Copia electrónica auténtica con cambio de formato",
            EE03: "Copia electrónica auténtica de documento en papel",
            EE04: "Copia electrónica parcial auténtica",
            EE99: "Otros",
        },
        tipusVia: {
            ALAMEDA: "Alameda",
            AVENIDA: "Avenida",
            BARRIO: "Barrio",
            BULEVAR: "Bulevar",
            CALLE: "Calle",
            CALLEJA: "Callejón",
            CAMINO: "Camino",
            CAMPO: "Campo",
            CARRERA: "Carrera",
            CARRETERA: "Carretera",
            CUESTA: "Cuesta",
            EDIFICIO: "Edificio",
            ENPARANTZA: "Plaza",
            ESTRADA: "Estrada",
            GLORIETA: "Glorieta",
            JARDINES: "Jardines",
            OTROS: "Otros",
            PARQUE: "Parque",
            PASAJE: "Pasaje",
            PASEO: "Paseo",
            PLAZA: "Plaza",
            PLAZUELA: "Plazuela",
            POBLADO: "Poblado",
            POLIGONO: "Polígono",
            RAMBLA: "Rambla",
            RONDA: "Ronda",
            RUA: "Rúa",
            SECTOR: "Sector",
            TRAVESIA: "Travesía",
            URBANIZACION: "Urbanización",
            VIA: "Vía",
		},
    },
    // Processos en segon pla amb seguiment en temps real (components/ProcesSegonPla.tsx). Els codis de tipus, pas i
    // fase venen del servidor (ProcesSegonPlaTipusEnumDto, TancamentExpedientPassos).
    procesSegonPla: {
        titol: "Proceso en segundo plano",
        registre: "Registro del proceso",
        iniciant: "Iniciando el proceso...",
        infoSegonPla: "Puede esperar o cerrar la ventana. El proceso continúa en segundo plano.",
        noDisponible: "No se ha podido consultar el estado del proceso. Recargue la página para ver cómo ha quedado.",
        veureProgres: "Ver el progreso",
        surt: "Salir",
        estatPas: {
            EN_CURS: "en curso",
            OK: "correcto",
            AVIS: "aviso",
            ERROR: "error",
        },
        tipus: {
            TANCAMENT_EXPEDIENT: {
                titol: "Cierre del expediente",
                ok: "El expediente se ha cerrado correctamente.",
                error: "No se ha podido cerrar el expediente",
                bloqueig: "Este expediente se encuentra en proceso de cierre por el usuario {{usuari}}. No se pueden hacer cambios hasta que finalice.",
                bloqueigPropi: "Está cerrando este expediente. No se pueden hacer cambios hasta que finalice.",
            },
        },
        pas: {
            TANCAMENT_COMPROVAR: "Comprobando si el expediente se puede cerrar",
            TANCAMENT_NOTIFICACIONS_CADUCADES: "Actualizando el estado de las notificaciones caducadas",
            TANCAMENT_REPROCESSAR_ANNEXOS: "Reprocesando los anexos de anotaciones con error",
            TANCAMENT_FIRMAR_DOCUMENT: "Firmando en servidor el documento «{{document}}»",
            TANCAMENT_ESBORRAR_NO_SELECCIONATS: "Eliminando los borradores no seleccionados para firmar",
            TANCAMENT_MARCAR_DEFINITIUS: "Marcando como definitivos los documentos del archivo",
            TANCAMENT_ESBORRAR_ESBORRANYS_ARXIU: "Eliminando los borradores del archivo",
            TANCAMENT_TANCAR_EXPEDIENT: "Cerrando el expediente",
            TANCAMENT_AVIS_NOTIFICACIO_NO_ACTUALITZADA: "No se ha podido actualizar el estado de la notificación {{notificacio}} del documento «{{document}}»",
            TANCAMENT_AVIS_ANNEX_FIRMA_SERVIDOR: "El documento «{{document}}» tiene errores de la anotación: se guardará una copia sin las firmas originales, firmada en servidor",
            TANCAMENT_AVIS_COMPROVAR_FIRMES_ERROR: "No se han podido comprobar las firmas del documento «{{document}}»: se firmará en servidor sin eliminar ninguna",
            TANCAMENT_INFO_ANNEX_MOGUT: "El anexo «{{document}}» se ha movido al archivo",
        },
        resultat: {
            CAP_NOTIFICACIO: "ninguna notificación pendiente de actualizar",
            NOTIFICACIONS_ACTUALITZADES: "notificaciones actualizadas: {{num}}",
            CAP_ANNEX: "ningún anexo con error",
            ANNEXOS_REPROCESSATS: "anexos con error: {{num}} (movidos al archivo: {{moguts}}, se firmarán en servidor: {{perFirmar}})",
        },
        fase: {
            MOURE_ANNEX: "Moviendo al archivo el anexo «{{document}}»",
            COMPROVAR_FIRMES: "Comprobando las firmas del documento",
            ELIMINAR_FIRMES: "Eliminando las firmas no válidas",
            FIRMAR_SERVIDOR: "Firmando en servidor",
            DESAR_ARXIU: "Guardando en el archivo",
            TANCAR_ARXIU: "Cerrando el expediente en el archivo",
            MARCAR_DEFINITIU: "Marcando como definitivo el documento «{{document}}»",
        },
        // Origen d'un error que ve d'un servei remot (pas.sistemaExtern, codis d'IntegracioCodiEnum)
        errorSistemaExtern: "error del servicio externo {{sistema}}",
        sistemaExtern: {
            FIRMA_SERVIDOR: "Firma en servidor",
            VALIDATE_SIGNATURE: "Validación de firmas",
            ARXIU: "Archivo digital",
            GES_DOC: "Gestor documental",
            NOTIB: "Notificaciones (NOTIB)",
            DISTRIBUCIO: "Distribución",
            CONVERSIO: "Conversión de documentos",
            PORTAFIRMES: "Portafirmas",
        },
    },
    navigate: {
        sitemap: "Mapa del sitio web",
        accessibilitat: "Accesibilidad",
        inici: "Inicio",
        expedient: "Expedientes",
        expedientPeticio: "Anotaciones de registro",
        usuariTasca: "Tareas",
        entitat: "Gestión de entidades",
        avis: "Gestión de avisos",
        exception: "Últimas excepciones producidas",
        integracio: "Seguimiento de integraciones",
        usuari: "Gestión de usuarios",
        massiu: {
            portafirmes: "Acción masiva: enviar documentos al portafirmas",
            firmasimpleweb: "Acción masiva: firmar documentos desde el navegador",
            canviEstat: "Acción masiva: Cambio de estado de expedientes",
            tancament: "Acción masiva: Cierre de expedientes",
            seguimentArxiuPendents: "Acción masiva: Custodiar elementos pendientes",
            csv: "Acción masiva: copiar enlace CSV",
            definitiu: "Acción masiva: marcar documentos como definitivos",
            canviPrioritats: "Acción masiva: Cambio de prioridad de expedientes",
            expedientPeticioCanviEstatDistribucio: "Acción masiva: Actualizar estado de las anotaciones en Distribución",
            procesarAnnexosPendents: "Acción masiva: Adjuntar anexos pendientes de anotaciones aceptadas",
            execucions: "Consulta acciones masivas",
        },
    },
    page: {
        comment: {
            label: "Comentarios",
            expedient: "Comentarios del expediente",
            tasca: "Comentarios de la tarea",
            metaExpedient: "Comentarios del procedimiento",
        },
        contingut: {
            grid: {
                nom: "Nombre",
                path: "Ruta del contenido",
                icona: {
                    expedient: "Expediente",
                    carpeta: "Carpeta",
                    document: "Documento",
                    intermedies: "Puede haber carpetas intermedias",
                },
            },
            detalle: {
                title: "Content details",
                dataProgramada: "Fecha en que se hará efectivo el envio de la notificación a Notific@",
                duracio: "Días naturales\nLa notificación estará disponible hasta las 23:59:59 del día introducido, expirando a las 00:00 del día siguiente. Sólo se aplica a Notificaciones Electrónicas. Puede indicarse tanto en número de días naturales, como con una fecha concreta.",
                dataCaducitat: "Días naturales\nLa notificación estará disponible hasta las 23:59:59 del día introducido, expirando a las 00:00 del día siguiente. Sólo se aplica a Notificaciones Electrónicas. Puede indicarse tanto en número de días naturales, como con una fecha concreta.",
                retard: "Dias que la notificación permanecerá en la sede antes de ser enviada via DEH o CIE",
            },
            tabs: {
                contingut: "Contenido",
                infoArxiu: "Información del archivo",
                dades: "Datos",
                interessats: "Interesados",
                remeses: "Remesas",
                publicacions: "Publicaciones",
                anotacions: "Anotaciones",
                versions: "Versiones",
                tasques: "Tareas",

                actions: "Acciones",
                move: "Movimientos",
                auditoria: "Auditoria",
            },
            log: {
                causa: "Accion causa",
                param: "Parametros",
                param1: "Parametro 1",
                param2: "Parametro 2",
                objecte: "Objeto",
            },
            moviment: {
                causa: "Movimiento causa",
                origen: "Origen",
                desti: "Destino",
            },
            action: {
                guardarArxiu: {
                    label: "Guarda en Arxiu",
                    ok: "Elemento '{{contingut}}' guardado en Arxiu",
                },
                move: {
                    label: "Mueve...",
                    title: "Mover contenido",
                    ok: "Documento '{{document}}' movido correctamente",
                },
                copy: {
                    label: "Copia...",
                    title: "Copiar contenido",
                    ok: "Documento '{{document}}' copiado correctamente",
                },
                vincular: {
                    label: "Vincula...",
                    title: "Vincular contenido",
                    ok: "Documento '{{document}}' vinculado correctamente",
                },
                cercaDocuments: {
                    label: "Buscar documentos",
                    text: "Texto a buscar (mín. 3 caracteres)",
                    clear: "Limpiar la búsqueda",
                    search: "Buscar",
                    ajuda: "Busca en el nombre, la descripción y el contenido de los documentos.\nPulsa Enter o el botón de buscar para lanzar la búsqueda.\nPuedes usar * para buscar fragmentos de palabras (p. ej. contrat* encuentra contrato, contratación...).",
                    noResults: "No se han encontrado resultados",
                },
                create: {
                    label: "Crea contenido",
                },
                history: {
                    label: "Histórico de acciones",
                    title: "Histórico de acciones del elemento",
                    detail: "Detalle de la acción",
                },
                infoArxiu: {
                    title: "Información obtenida del archivo",
                    label: "Información archivo",
                },
                importarExpedient: {
                    label: "Importa expediente relacionado...",
                    title: "Expedientes relacionados",
                },
                seguimentPortafirmes: {
                    label: "Seguimiento Portafirmas",
                    title: "Seguimiento Portafirmas",
                },
                seguimentvf: {
                    label: "Seguiment Viafirma",
                    title: "Detalles de la firma",
                },
                custodiar: {
                    label: "Custodia",
                },
                replay: {
                    label: "Recupera",
                    ok: "El contenido se ha recuperado correctamente",
                    massiveOk: "Los contenidos se han recuperado correctamente",
                },
                delete: {
                    ok: "El contenido se ha eliminado correctamente",
                    massiveOk: "Los contenidos se han eliminado correctamente",
                },
            },
            history: {
                create: "Creación",
                update: "Modificación",
                user: "Usuario",
                date: "Fecha",
            },
            alert: {
                valid: "Este contenido tiene errores de validación",
                metaNode: "Este documento carece de un tipo de documento",
                guardarPendent: "Pendiente de guardar en archivo",
                fileSize: "El tamaño máximo permitido para el fichero es de {{maxSize}}",
            },
        },
        anotacio: {
            filter: {
                title: "Anotaciones de registro"
            },
            tabs: {
                resum: "Resumen",
                estat: "Estado",
                registre: "Información registro",
                interessats: "Interesados",
                annexos: "Anexos",
                justificant: "Justificante",
            },
            detall: {
                title: "Detalles de la anotación de registro",
                estatView: "Estado",
                dataAlta: "Fecha alta",
                observacions: "Motivo",
                rejectedDate: "Fecha rechazo",
                acceptedDate: "Fecha aceptación",
                usuariActualitzacio: "Usuario",
                pendentDistribucio: "Esta anotación está pendiente de actualizar el estado en Distribución.",
            },
            action: {
                justificant: {
                    label: "Descarga justificante",
                    ok: "El justificante se ha descargado correctamente",
                },
                acceptar: {
                    label: "Acepta...",
                    button: "Acepta",
                    title: "Acepta o incorpora anotación",
                    ok: "La anotación se ha aceptado correctamente",
                },
                incorporar: {
                    label: "Incorpora...",
                },
                rebutjar: {
                    label: "Rechaza...",
                    button: "Rechaza",
                    title: "Rechazar expediente",
                    ok: "La anotación se ha rechazado correctamente",
                },
                revertRebutjar: {
                    label: "Revertir el rechazo...",
                    button: "Revierte",
                    title: "Revertir el rechazo de la anotación",
                    ok: "La anotación se ha revertido correctamente",
                },
                canviProcediment: {
                    label: "Modifica...",
                    title: "Cambiar procedimiento",
                    ok: "La anotación {{data.identificador}} se ha modificado correctamente",
                },
                canviEstatDistribucio: {
                    label: "Cambia estado a distribución",
                    ok: "El estado ha cambiado correctamente",
                    massiveOk: "Se ha programado una acción masiva para actualizar el estado de '{{data.num}}' anotaciones.",
                },
                descargarAnnex: {
                    label: "Descarga anexo",
                    ok: "Anexo descargado correctamente",
                },
                procesarAnnexosPendents: {
                    label: "Adjunta",
                    ok: "El anexo se ha procesado correctamente",
                    massiveOk: "Se ha programado una acción masiva para procesar '{{data.num}}' anexos.",
                    info: "Si se ha producido algún error al aceptar una anotación desde la pantalla de Anotaciones, de manera que alguno de los documentos de la anotación no se haya adjuntado al expediente, desde este listado podrá volver a intentar adjuntar el documento al expediente.",
                },
                firma: {
                    label: "Firmas",
                    title: "Firmas",
                    firmaTitol: "Firma",
                    firmaTipus: "Tipo firma",
                    firmaPerfil: "Perfil firma",
                    fitxer: "Fichero",
                    descarregar: "Descarga el fichero de firma",
                    firmaCsvRegulacio: "CSV regulación",
                    autoFirma: "Firmado para RIPEA",
                    autoFirmaInfo: "RIPEA ha añadido automáticamente esta firma al anexo de la anotación de registro para guardarlo como definitivo en el archivo",
                    firmaDetalls: "Detalles de los firmantes",
                    senseFirmes: "No se ha podido obtener la información de las firmas de este anexo.",
                    detalls: {
                        data: "Fecha",
                        dataNd: "N/D",
                        nif: "NIF",
                        nom: "Nombre",
                        emissor: "Emisor",
                    },
                },
                consultar: {
                    label: "Consulta",
                    ok: "La anotación se ha consultado y guardado correctamente",
                    massiveOk: "Se han consultado y guardado correctamente {{data.num}} anotaciones",
                },
                reintentar: {
                    title: "Selecciona tipo de documento para el anexo/anexos pendientes",
                },
                subsanarAnnexos: {
                    label: "Subsanar anexos con error",
                    title: "Subsanar anexos con error",
                    ok: "Los anexos se han subsanado correctamente",
                    info: "Selecciona el tipo de documento para cada anexo que quedó con error al aceptar la anotación y vuelve a intentar adjuntarlo al expediente.",
                    tipusDocument: "Tipus de document",
                },
                afegirJustificant: {
                    label: "Añade justificante a expediente",
                    title: "Añadir justificante de registro al expediente",
                    ok: "El justificante de registro se ha añadido correctamente al expediente",
                    info: "No se pudo incorporar el justificante de registro de la anotación al expediente. Selecciona el tipo de documento y vuelve a intentar añadirlo.",
                }
            }
        },
        tasca: {
            title: "Tarea",
            dataLimitEstat: {
                expirada: "Fecha límite vencida",
                propera: "Fecha límite próxima",
                finalitzadaForaTermini: "Finalizada fuera de plazo",
            },
            view: {
                title: "Tipo de vista",
                table: "Vista de tabla",
                calendar: "Vista de calendario",
                kanban: "Vista por estado",
            },
            kanban: {
                todo: "Por hacer",
                progress: "En progreso",
                done: "Completado",
                changeEstat: {
                    motiu: "Cambio de estado desde la vista kanban",
                },
            },
            detall: {
                title: "Detalles de la tarea",
                metaExpedientTasca: "Tipo de tarea",
                metaExpedientTascaDescription: "Descripción tipo de tarea",
                createdBy: "Creada por",
                responsablesStr: "Responsables",
                responsableActual: "Responsable actual",
                delegat: "Delegado",
                observadors: "Observadores",
                dataInici: "Fecha inicio",
                duracio: "Duración",
                duracioFormat: {
                    expirada: "Fecha límite expirada.",
                    avui: "La fecha límite es hoy.",
                    falten: "Faltan {{count}} días.",
                    mateixDia: "El mismo día.",
                    i: " y ",
                    setmana_1: "1 semana",
                    setmana_n: "{{count}} semanas",
                    dia_1: "1 día",
                    dia_n: "{{count}} días",
                },
                dataLimit: "Fecha limite",
                estat: "Estado",
                prioritat: "Prioridad",
            },
            action: {
                new: {
                    label: "Nueva Tarea",
                    ok: "La tarea {{data.metaExpedientTasca.description}} se ha creado correctamente",
                },
                tramitar: {
                    label: "Tramita",
                },
                iniciar: {
                    label: "Inicia",
                    ok: "La tarea se ha iniciado correctamente",
                },
                rebutjar: {
                    label: "Rechaza...",
                    button: "Rechaza",
                    title: "Rechazar tarea",
                    ok: "La tarea se ha rechazado correctamente",
                },
                cancel: {
                    label: "Cancela",
                    title: "¿Seguro de que desea cancelar esta tarea?",
                    ok: "La tarea se ha cancelado correctamente",
                },
                finalitzar: {
                    label: "Finaliza",
                    ok: "La tarea se ha finalizado correctamente",
                },
                reassignar: {
                    label: "Reasigna...",
                    button: "Reasigna",
                    title: "Reasignar tarea",
                    ok: "La tarea se ha reasignado correctamente",
                },
                delegar: {
                    label: "Delega...",
                    button: "Delega",
                    title: "Delegar tarea",
                    ok: "La tarea se ha delegado correctamente",
                },
                retomar: {
                    label: "Cancela delegación...",
                    button: "Cancela delegación",
                    title: "Cancelar delegación de tarea",
                    ok: "La delegación de la tarea se ha cancelado correctamente",
                },
                changeDataLimit: {
                    label: "Modifica fecha límite...",
                    button: "Modifica fecha límite",
                    title: "Cambiar fecha límite",
                    ok: "La tarea se ha modificado correctamente",
                },
                changePrioritat: {
                    label: "Cambia prioridad...",
                    button: "Cambia prioridad",
                    title: "Modificar prioridad de la tarea",
                    ok: "La tarea se ha modificado correctamente",
                },
                reobrir: {
                    label: "Reabre...",
                    button: "Reabre",
                    title: "Reabrir tarea",
                    ok: "La tarea se ha reabierto correctamente",
                },
                comment: {
                    ok: "Comentario añadido a la tarea",
                },
            },
        },
        interessat: {
            title: "Interesado",
            rep: "Representante",
            detall: {
				tipus: "Tipo",
                nif: "NIF/CIF/NIE",
                nom: "Nombre",
                raoSocial: "Razón social",
                llinatges: "Apellidos",
                telefon: "Teléfono",
                email: "Correo electrónico",
                incapacitat: "Incapacidad",
                direccio: "Dirección",
                direccioPostal: "Dirección postal",
                entregaDehObligat: "DEH obligada?",
            },
            action: {
                detail: {
                    title: "Detalle del interesado",
                },
                new: {
                    label: "Nuevo Interesado",
                    ok: "El interesado {{data.documentNum}} se ha creado correctamente",
                },
                update: {
                    ok: "El interesado {{data.documentNum}} se ha modificado correctamente",
                },
                delete: {
                    label: "Borra Interesado",
                    check: "Esta seguro de que quiere seguir con esta acción?",
                    description: "Una vez borrado no se prodra recuperar",
                    ok: "El interesado {{data.documentNum}} se ha borrado correctamente",
                },
                createRep: {
                    label: "Añade Representante",
                    ok: "El representante {{data.documentNum}} se ha creado correctamente",
                },
                updateRep: {
                    label: "Modifica Representante",
                    ok: "El representante {{data.documentNum}} se ha modificar correctamente",
                },
                deleteRep: {
                    label: "Elimina Representante",
                    check: "Esta seguro de que quiere seguir con esta acción?",
                    description: "Una vez borrado no se prodra recuperar",
                    ok: "El representante {{data.documentNum}} se ha borrado correctamente",
                },
                importar: {
                    label: "Importa...",
                    title: "Importar interesados",
                    ok: "Interesados importados correctamente",
                },
                exportar: {
                    label: "Exporta...",
                    ok: "Interesados exportados correctamente",
                    hint: "Seleccione los interesados que desea exportar.",
                },
                importSGD: {
                    label: "Importa interesados desde Registro...",
                    title: "Importar interesados desde Registro",
                    ok: "Interesados importados correctamente",
                },
				gestGrups: {
				    label: "Gestiona grupos...",
					title: "Gestionar grupos",
				    ok: "Grupos modificados correctamente",
				},
            },
            grid: {
                title: "Interesados del fichero",
                representant: "Representante",
				tipus: {
					label: "Tipo",
					personaFisica: "Persona física",
					personaJuridica: "Persona jurídica",
					administrador: "Administrador",
				},
            },
            alert: {
                incapacitat: "En caso de titular con incapacidad es obligatorio indicar un destinatario.",
                jaExistentExpedient: "Ya existe en el expediente",
            },
			grup: {
				title: "Grupos de interesados",
				action: {
					new: {
						ok: "Grupo creado correctamente",
					},
					update: {
						ok: "Grupo modificado correctamente",
					},
					delete: {
					    label: "Borra Grupo",
					    check: "Esta seguro de que quiere seguir con esta acción?",
					    description: "Una vez borrado no se prodra recuperar",
					    ok: "El grupo {{data.nom}} se ha borrado correctamente",
					},
				},
			},
        },
        expedient: {
            title: "Expediente",
            filter: {
                title: "Expedientes"
            },
            detall: {
                title: "Información del expediente",
                procedimentServei: "Procedimiento o servicio: ",
                estat: "Estado: ",
                prioritat: "Prioritad: ",
                agafatPer: "Cogido por",
                avisos: "Avisos",
            },
            action: {
                new: {
                    label: "Nuevo expediente",
                    title: "Crear nuevo expediente",
                    ok: "El expediente '{{data.nom}}' se ha creado correctamente.",
                },
                update: {
                    label: "Modifica...",
                    title: "Modificar expediente",
                    ok: "El expediente '{{data.nom}}' se ha modificado correctamente.",
                },
                detall: {
                    label: "Gestiona",
                },
                importar: {
                    label: "Importa expediente",
                    ok: "El expediente se ha importado correctamente",
                },
                agafar: {
                    label: "Bloquea",
                    ok: "El expediente '{{expedient}}' ha sido cogido por el usuario '{{user}}'",
                },
                follow: {
                    label: "Sigue",
                    ok: "EL usuario '{{user}}' ha empezado a seguir al expediente '{{expedient}}'.",
                },
                unfollow: {
                    label: "Deja de seguir",
                    ok: "EL usuario '{{user}}' ha dejado de seguir al expediente '{{expedient}}'.",
                },
                retornar: {
                    label: "Devuelve",
                    ok: "El expediente '{{expedient}}' ha sido devuelto al gestor original '{{user}}'",
                },
                lliberar: {
                    label: "Libera",
                    ok: "El expediente '{{expedient}}' ha sido liberado",
                },
                eliminar: {
                    label: "Elimina",
                    ok: "El expediente '{{data.nom}}' ha sido borrado correctamente",
                },
                close: {
                    label: "Cierra...",
                    button: "Cierra",
                    title: "Cerrar expediente",
                    titleMassive: "Cerrando masivamente {{num}} expedientes",
                    ok: "El expediente '{{expedient}}' ha sido cerrado correctamente",
                },
                open: {
                    label: "Reabre",
                    description: "¿Desea reabrir el epediente?",
                    ok: "El expediente '{{expedient}}' ha sido reabierto correctamente",
                },
                download: {
                    label: "Descarga documentos...",
                    button: "Descarga seleccionados",
                    title: "Selección documentos",
                    ok: "Los documentos se han descargado correctamente",
                },
                exportFullCalcul: {
                    label: "Exporta hoja de cálculo",
                    ok: "La hoja de cálculo se ha descargado correctamente",
                },
                exportZIP: {
                    label: "Exporta índice ZIP",
                    button: "Exporta ZIP",
                    title: "Exportar documentos a ZIP",
                    ok: "El documento ZIP se ha descargado correctamente",
                },
                exportPDF: {
                    label: "Exporta índice PDF",
                    ok: "El documento PDF se ha descargado correctamente",
                },
                exportCSV: {
                    label: "Exporta CSV",
                    ok: "El indice CSV se ha descargado correctamente",
                },
                exportEXCEL: {
                    label: "Exporta índice EXCEL",
                    ok: "El índice EXCEL se ha descargado correctamente",
                },
                exportPDF_ENI: {
                    label: "Indice PDF y exportación ENI",
                    ok: "El documento se ha descargado correctamente",
                },
                exportENI: {
                    label: "Exportación ENI",
                    ok: "El documento ENI se ha descargado correctamente",
                },
                exportINSIDE: {
                    label: "Exportación INSIDE",
                    ok: "El documento INSIDE se ha descargado correctamente",
                },
                exportDocs: {
                    label: "Exportar documentos de los exp. seleccionados...",
                    ok: "Los documentos se han exportado correctamente",
                },
                export: {
                    label: "Exporta los documentos...",
                    button: "Exporta los documentos",
                    title: "Exportar documentos",
                    ok: "Los documentos se han descargado correctamente",
                },
                sincronitzar: {
                    label: "Sincroniza estado con archivo",
                    ok: "El estado del archivo ha sido sincronizado",
                },
                changePrioritat: {
                    label: "Cambia prioridad...",
                    button: "Cambia prioridad",
                    title: "Modificar prioridad del expediente",
                    ok: "La prioridad del expediente '{{expedient}}' se ha modificado correctamente.",
                    massiveOk: "Se ha cambiado la prioridad de '{{data.num}}' expedientes",
                },
                changeEstat: {
                    label: "Cambia estado...",
                    button: "Cambia estado",
                    title: "Modificar estado del expediente",
                    ok: "El estado del expediente '{{expedient}}' se ha modificado correctamente.",
                    massiveOk: "Se ha cambiado el estado de '{{data.num}}' expedientes",
                },
                assignar: {
                    label: "Asigna...",
                    button: "Asigna",
                    title: "Asignar expediente a usuario",
                    ok: "El expediente '{{expedient}}' se ha assignado correctamente.",
                },
                relacio: {
                    label: "Relaciona...",
                    button: "Relaciona",
                    title: "Relacionar expediente",
                    ok: "Las relaciones del expediente '{{expedient}}' han cambiado correctamente.",
                },
                eliminarRelacio: {
                    label: "Elimina relación",
                    ok: "La relación entre los 2 expedientes se ha eliminado correctamente.",
                },
                excelInteressats: {
                    title: "Descarga plantilla para importar interesados Excel",
                    ok: "Los interesados se han exportado correctamente",
                },
                impDocMass: {
                    label: "Importa documentos a los exp. seleccionados...",
                    title: "Importación de documentos",
                    mssg: "Los documentos que adjunte se incorporarán a los {{num}} expedientes seleccionados",
                    warning: "Los expedientes deben pertenecer al mismo procedimiento.",
                    overwriteHelp: "Si se marca, el documento sustituirá al último documento activo del mismo tipo en el expediente (si el tipo es único, el documento existente), que se moverá a la papelera. Si no existe ninguno, se creará uno nuevo. No se pueden sobrescribir documentos firmados, pendientes de firma o definitivos: este documento concreto fallará, pero la importación continuará con el resto de documentos y expedientes.",
                },
                exportMass: {
                    unic: "Exporta el expediente...",
                    label: "Exportar expedientes seleccionados..",
                    title: "Exportar expedientes seleccionados",
                    titleUni: "Exportar expediente",
                    info: "Puede seleccionar varios formatos de exportación a la vez. La exportación se realizará en segundo plano, y una vez finalizada, podrá descargar el documento generado desde el listado de acciones masivas.",
                    info2: "Puede seleccionar varios formatos de exportación a la vez. La exportacion puede tardar unos instantos, una vez finalizada, se iniciará la descarga automáticamente.",
                },
                comment: {
                    ok: "Comentario añadido al expediente '{{data.expedient.description}}'",
                },
				moureTot: {
					label: "Muévelo todo...",
                    button: "Muévelo todo",
				    title: "Mover todo al expediente destino",
				    ok: "La acción masiva para mover el expediente '{{expedient}}' se ha creado correctamente.",
				},
            },
            alert: {
                owner: "Es necesario reservar el expediente para poder modificarlo",
                alert: "Este expediente tiene alertas pendientes de leer",
                validation: "Este expediente tiene errores de validación",
                esborranys: "Existen documentos en estado borrador (B) que deben pasarse a definitivos o eliminarse del expediente si se quiere cerrar el expediente.\nEsta acción hará que los documentos pasen a formar parte del expediente definitivamente y no se podrán eliminar.",
                borradors: "Este expediente contiene borradores que serán eliminados al cerrarlo. A continuación tiene la possibilidad de marcar los borradores para que sean firmados con firma de servidor antes del cierre del expediente y así se evitará su eliminación. Si los documentos contienen alguna firma inválida, éstas serán eliminadas, y se volverá a firmar el documento en servidor.",
                notificacio: "Este expediente contiene notificaciones caducadas no finalizadas. Se intentará actualitzar su estado. Si llega nueva información de las notificaciones pendientes, se guardará el justificante de recepción en RIPEA, pero no en el Archivo digital.",
                documents: "Este expediente contiene documentos de anexos de anotaciones con errores. Se intentarán reprocesar al cerrar, y en caso de que no sea posible moverlos, se guardará una copia de éstos en el Archivo digital sin las firmas originales (tanto el documento original como la copia, se podrán seguir consultando desde la pestaña de contenido del expediente).",
                documentsFaltants: "Este expediente no tiene todos los tipos de documentos obligatorios. Como administrador puede cerrarlo igualmente, indicando el motivo del cierre. Los tipos de documentos que faltan son:",
                errorEnviament: "Este expediente tiene envíos con errores",
                errorNotificacio: "Este expediente tiene notificaciones con errores",
                ambEnviamentsPendents: "Este expediente tiene envíos pendientes de Portafirmas",
                ambNotificacionsPendents: "Este expediente tiene notificaciones pendientes",
                canviEstat: "Es necesario seleccionar un procedimiento para poder realizar la acción masiva",
				moureTot: {
					info: "El expediente se encuentra actualmente bloqueado debido a una ejecución en segundo plano en curso.\nHasta que esta finalice, no será posible realizar modificaciones. Consulte las acciones masivas pendientes para conocer su estado.",
					title: "Estás a punto de iniciar una acción masiva que moverá la siguiente información hacía el expediente destino:",
					items: [
						"Los documentos y carpetas",
					  	"Los interesados",
					  	"Los seguidores",
					  	"Los expedientes relacionados",
					  	"Las anotaciones de registro",
					  	"Los comentarios"
					],
				},
            },
            modal: {
                seguidors: {
                    label: "Seguidores",
                    title: "Seguidores del expediente",
                    noResults: "Este expediente no tiene seguidores.",
                },
            },
            results: {
                checkDelete: "¿Está seguro de que quiere borrar este contenido? Si contenia firmas en curso, seran canceladas.",
                checkRelacio: "¿Está seguro de que quiere borrar esta relación?",
                actionOk: "La acción se ha ejecutado correctamente.",
                actionBackgroundOk: "La acción se ha preparado para su ejecución en segundo plano. Puede consultar el estado del proceso desde el listado de acciones masivas.",
            }
        },
        arxiu: {
            detall: {
                arxiuUuid: "Identificador arxiu",
                fitxerNom: "Nombre del documento",
                serie: "Serie documental",
                arxiuEstat: "Estado en arxiu",
                dades: "Datos generales",
                fitxerContentType: "Tipo MIME",
                metadata: "Metadatos ENI",
                versions: "Versión",
                identificador: "Identificador",
                organ: "Órgano",
                dataCaptura: "Fecha captura",
                dataApertura: "Fecha apertura",
                dataTancament: "Fecha de cierre",
                origen: "Origen",
                estadoElaboracion: "Estado elaboración",
                tipoDocumental: "Tipo documental NTI",
                format: "Formato nombre",
                clasificacion: "Clasificación",
                estat: "Estado",
                interessats: "Interesados",
                firmes: "Tipo de firma",
                documentOrigen: "Documento origen id",
            },
            firma: {
                title: "Firma",
                perfil: "Perfil de firma",
                fitxerNom: "Nombre del fichero",
                tipusMime: "Tipo MIME",
                contingut: "CSV",
                csvRegulacio: "Regulación CSV",
                responsableNom: "Nombre del responsable",
                responsableNif: "NIF del responsable",
                data: "Fecha de la firma",
                emissorCertificat: "Emisor del certificado"
            },
            tabs: {
                resum: "Información",
                fills: "Hijos",
                firmes: "Firmas",
                data: "Metadatos",
            },
        },
        document: {
            title: "Documento",
            view: {
                title: "Tipo de vista",
                estat: "Vista por estado",
                nullEstat: "Sin estado",
                tipus: "Vista por tipo documento",
                carpeta: "Vista por carpeta",
            },
            tabs: {
                resum: "Contenido",
                version: "Versiones",
                file: "Fichero",
                scaner: "Escaneo",
                firmes: "Firmas",
            },
            detall: {
                createdDate: "Fecha de creación",
                createdBy: "Creado por",
                dataCaptura: "Fecha de captura",
                csv: "CSV",
                flux: "Existe un flujo de firma predefinido. La creación de un nuevo flujo de firma implica sobrescribir el seleccionado.",
                summarize: "Generar título y descripción con inteligencia artificial.\n(Requiere haber adjuntado un documento previamente)",
                documentOrigenFormat: "Formato: ES_<Órgano>_<AAAA>_<ID_específico>",
                dataBasic: "Datos básicos",
                dataInteressat: "Datos interesado",
                dataEspecific: "Datos específicos",
                dataOther: "Otros datos",
                senseTipus: "Sin tipo asignado",
                extensio: "Extensión",
                ruta: "Ruta",
                mida: "Tamaño",
                tipusDocumentDefault: "Tipo de documento a aplicar a todos los ficheros",
            },
            action: {
                new: {
                    dropMessg: "Arrastra el fichero aquí o sobre la tabla...",
                    ok: "El documento {{data.nom}} se ha creado correctamente"
                },
                update: {
                    ok: "El documento {{data.nom}} se ha modificado correctamente"
                },
                delete: {
                    label: "Elimina",
                    check: "¿Está seguro de que quiere borrar este contenido?",
                    description: "Una vez borrado no se podrá recuperar. Si contenia firmas en curso, seran canceladas.",
                    ok: "El documento {{data.nom}} se ha eliminado correctamente"
                },
                pinbal: {
                    label: "Consulta PINBAL...",
                    button: "Consulta",
                    title: "Nueva consulta PINBAL",
                    ok: "Se ha creado el documento a partir de la consulta pinbal '{{codiServeiPinbal}}'",
                    formulari: {
                        carregant: "Cargando los datos específicos del servicio PINBAL...",
                        error: "No se han podido obtener los datos específicos del servicio PINBAL",
                        validacio: {
                            EXPRESSIO_REGULAR: "Los caracteres que pueden usarse en este campo están limitados: {{expressio}}",
                            NUM_RANG: "Número entero entre {{minim}} y {{maxim}}.",
                            NUM_MINIM: "Número entero igual o superior a {{minim}}.",
                            NUM_MAXIM: "Número entero igual o inferior a {{maxim}}.",
                            DATA_COMPARACIO: {
                                LT: "Debe ser anterior a «{{camp}}».",
                                LTE: "Debe ser igual o anterior a «{{camp}}».",
                                GT: "Debe ser posterior a «{{camp}}».",
                                GTE: "Debe ser igual o posterior a «{{camp}}».",
                                EQ: "Debe coincidir con «{{camp}}».",
                                NEQ: "Debe ser distinta de «{{camp}}».",
                            },
                            DATA_DIFERENCIA: {
                                LT: "La diferencia con «{{camp}}» debe ser inferior a {{durada}}.",
                                LTE: "La diferencia con «{{camp}}» debe ser como máximo de {{durada}}.",
                                GT: "La diferencia con «{{camp}}» debe ser superior a {{durada}}.",
                                GTE: "La diferencia con «{{camp}}» debe ser como mínimo de {{durada}}.",
                                EQ: "La diferencia con «{{camp}}» debe ser exactamente de {{durada}}.",
                                NEQ: "La diferencia con «{{camp}}» no puede ser de {{durada}}.",
                            },
                            unitatSingular: {DIES: "{{n}} día", MESOS: "{{n}} mes", ANYS: "{{n}} año"},
                            unitatPlural: {DIES: "{{n}} días", MESOS: "{{n}} meses", ANYS: "{{n}} años"},
                        },
                    },
                },
				import: {
					close: {
					    check: "¿Está seguro de que desea cerrar esta ventana?",
					    description: "La importación continuará en segundo plano y podrá consultar el resultado en el expediente más tarde.",
					},
					cancel: {
					    check: "¿Está seguro de que desea cancelar la importación?",
					    description: "Los documentos importados hasta este momento se conservarán en el expediente.",
					},
				},
				importSgd: {
				    label: "Importa documentos SGD...",
				    title: "Importación de documentos desde el SGD",
				    ok: "Documentos importados correctamente",
					interessats: "Selecciona los interesados que desea asociar al expediente",
					interessat: {
						tipus: {
							1: "Administración",
							2: "Persona física",
							3: "Persona jurídica",
						},
					},
					resultat: {
						title: "Resultado:",
						ok: "Proceso importación completado",
						documents: "Documentos procesados correctamente: ",
						interessats: "Interesados procesados correctamente: ",
						carpetes: "Carpetas creadas correctamente: ",
						errors: "Errores detallados: ",
					}
				},
                importZip: {
                    label: "Importa desde ZIP...",
                    title: "Importación de documentos desde un ZIP",
                    ok: "Documentos importados correctamente",
					resultat: {
						title: "Resultado:",
						ok: "Proceso importación completado",
						documents: {
							ok: "Documentos procesados correctamente: ",
							ko: "Documentos con error: ",
							firma: "Documentos con error de firma: ",
						},
						carpetes: {
							ok: "Carpetas creadas correctamente: ",
						},
						tamany: "Tamaño total procesado: ",
						errors: "Errores detallados: ",
					},
                },
                detall: {
                    label: "Detalles",
                    noUuid: "El documento no está sincronizado con el archivo",
                },
                imprimible: {
                    label: "Copia auténtica imprimible",
                    ok: "La copia auténtica imprimible se ha descargado correctamente"
                },
                original: {
                    label: "Descarga original",
                    ok: "El documenmto original se ha descargado correctamente",
                },
                download: {
                    firma: "Descarga firma",
                    ok: "El documento se ha descargado correctamente",
                },
                firma: {
                    label: "Firma desde el navegador....",
                    button: "Inicia proceso de firma",
                    title: "Firmar desde el navegador",
                    ok: "Documento firmado correctamente",
                },
                view: {
                    label: "Visualiza",
                    title: "Visualizar",
                    error: "No se ha podido previsualizar el documento.",
                },
                csv: {
                    label: "Copia enlace CSV",
                    ok: "Enlace CSV copiado correctamente",
                },
                portafirmes: {
                    label: "Envia a portafirmas...",
                    button: "Envia a portafirmas",
                    title: "Enviar documento a portafirmas",
                    ok: "Documento '{{document}}' enviado a portafirmas",
                },
                toPDF: {
                    description: "Se cambiará el formato del documento antes de enviarlo al portafirmas",
                    title: "Visualizar versión PDF",
                },
                firmar: {
                    label: "Firma desde el navegador...",
                    button: "Inicia proceso de firma",
                },
                viaFirma: {
                    label: "Envia viaFirma...",
                    button: "Enviar a ViaFirma",
                    title: "Enviar documento a ViaFirma",
                    ok: "Documento '{{document}}' enviado a viaFirma",
                },
                mail: {
                    label: "Envia via email...",
                    button: "Envia via email",
                    title: "Enviar documento por email",
                    ok: "Documento '{{document}}' enviado via email",
                },
                seguiment: {
                    label: "Seguimiento portafirmes",
                    title: "Detalles de la firma",
                },
                cancel: {
                    label: "Cancelar envío",
                    ok: "La firma ha sido cancelada correctamente",
                    check: "Confirme la acción",
                    description: "¿Seguro que desea cancelar la firma actualmente en proceso?",
                },
                notificar: {
                    label: "Notifica o comunica...",
                    button: "Notifica",
                    title: "Crear notificación documento",
                    ok: "Notificación creada correctamente",
                    enviament: "Envío",
                    titular: "Titular",
                    dadesPendents: "Faltan datos para la entrega postal: {{camps}}.",
                    camps: {
                        pais: "país",
                        provincia: "provincia",
                        municipi: "municipio",
                        codiPostal: "código postal",
                        adresa: "dirección",
                        adresaPoblacio: "población",
                        adressaTipusVia: "tipo de vía",
                    },
                    entregaPostal: {
                        cieInactiu: "El procedimiento no tiene activa en NOTIB la entrega postal por CIE (Centro de Impresión y Ensobrado) para el órgano gestor del expediente",
                        cieNoVerificat: "No se ha podido verificar en NOTIB si el procedimiento tiene activa la entrega postal por CIE (Centro de Impresión y Ensobrado) para el órgano gestor del expediente. Si no la tiene, NOTIB rechazará el envío postal.",
                    },
                    alert: {
                        interessatsAmbAvis: {
                            title: "Hay notificaciones con destinatario sin NIF/NIE. Estas notificaciones no se pueden enviar a la carpeta ciudadana, ya que es necesario un NIF o NIE para acceder a ella.",
                            description: "Las notificaciones sin NIF/NIE son las siguientes:",
                            marcat: {
                                title: "Si ha marcado entrega postal:",
                                description: "La notificación se enviará por correo postal, siempre que el órgano gestor tenga definido un CIE (Centro de Impresión y Ensobrado).",
                            },
                            noMarcat: {
                                title: "Si NO ha seleccionado entrega postal:",
                                description: "La notificación telemática no se realizará. En su lugar se enviará un correo electrónico de aviso informando al titular de que en breve recibirá una notificación por correo postal.",
                                warning: "Es necesario que realice la notificación en papel."
                            },
                        },
                        administracioSir: {
                            title: "Uno de los interesados seleccionados es una administración SIR.",
                            warning: "TODOS los envíos se realizarán como tipo COMUNICACIÓN",
                        },
                        format: {
                            document: "El formato del documento actual es: .{{extension}}",
                            noSir: "Canal No-SIR: Los formatos admitidos son pdf y zip.",
                            sir: "Canal SIR: Los formatos admitidos son jpg, jpeg, odt, odp, ods, odg, docx, xlsx, pptx, pdf, png, rtf, svg, tiff, txt, xml y xsig.",
                        },
                    },
                },
                notificarMasiva: {
                    label: "Notifica o comunica...",
                    ok: "Se ha generado el documento ZIP que contiene los elementos seleccionados",
                    error: {
                        noFirmats: "No se pueden notificar documentos sin firmar: {{noms}}",
                    },
                    tipusDoc: {
                        title: "Tipo del documento a notificar",
                        titleZip: "Tipo del documento ZIP a notificar",
                        description: "Elija el tipo de documento que se aplicará al documento generado con los documentos seleccionados.",
                        button: "Genera",
                    },
                    ordre: {
                        title: "Orden de los documentos",
                        description: "Elija el orden en que se deben combinar los documentos dentro del PDF que se generará.",
                        info: "Puede combinar los documentos en un único PDF, o comprimirlos en un fichero ZIP. En ambos casos se generará un nuevo documento, que será el que se notifique. El orden solo se aplica al PDF.",
                        button: "Combina (PDF)",
                        buttonZip: "Comprime (ZIP)",
                        pujar: "Mover hacia arriba",
                        baixar: "Mover hacia abajo",
                    },
                },
                comunicar: {
                    label: "Comunica...",
                },
                publicar: {
                    label: "Publica...",
                    button: "Publica",
                    title: "Crear publicación",
                    ok: "Publicación creada correctamente",
                },
                descarregarOriginal: {
                    label: "Documento original",
                    ok: "El documento original se ha descargado correctamente"
                },
                descarregarImprimible: {
                    label: "Descarga copia auténtica",
                    ok: "La copia auténtica se ha descargado correctamente",
                },
                changeType: {
                    label: "Cambia tipo...",
                    button: "Cambia tipo",
                    title: "Cambiar tipo",
                    ok: "Los documentos se han modificado correctamente",
                },
                definitive: {
                    label: "Convierte a definitivo",
                    description: "Esta acción hará que los documentos pasen a formar parte del expediente de forma definitiva y no se podrán eliminar.",
                    ok: "Documento '{{document}}' cambiado a definitivo",
                    massiveOk: "Se han marcado como definitivos '{{data.num}}' documentos",
                },
            },
            alert: {
                import: "Documento importado",
                delete: "Documento borrador",
                firma: "Documento firmado",
                original: "Este documento contenía firmas inválidas y se ha clonado y firmado en servidor para poder guardarlo en el Archivo Digital. Se puede descargar el original desde el menú de acciones",
                custodiar: "Pendiente de custodiar documento firmado de portafrimes",
                moure: "El documento de la anotación está pendiente de mover a la serie documental del procedimiento",
                moureJustificant: "Pendiente de mover el documento a la serie documental definitiva del expediente. No afecta a la tramitación.",
                definitiu: "Documento definitivo",
                firmaPendent: "Pendiente de firmar",
                firmaParcial: "Firmado parcialmente",
                errorPortafirmes: "Error al enviar al portafirmas",
                funcionariHabilitatDigitalib: "Es necesario ser un funcionario habilitado en DIGITALIB",
                folder: "En caso de no seleccionar una carpeta se importarán los documentos directamente en el expediente.",
                scaned: "El proceso de escaneo se ha realizado con éxito.",
                arxiuDefinitiu: "Los cambios sólo se guardarán en RIPEA (El Archivo digital no permite modificar los documentos en estado definitivo)",
                view: "Solo para PDF, ODT y DOCX",
                portafirmes: "Es necesario seleccionar un procedimiento y un tipo de documento para poder realizar la acción masiva",
                documentsZip: "Se debe seleccionar al menos un documento para realizar la importación",
            },
            versio: {
                title: "Versión",
                data: "Fecha",
                arxiuUuid: "Archivo UUID",
            },
        },
        carpeta: {
            title: 'Carpeta',
            detail: {
                tite: "Detalle de la carpeta",
            },
            action: {
                new: {
                    label: "Carpeta...",
                    ok: "Carpeta '{{data.nom}}' creada correctamente",
                },
                update: {
                    label: "Modifica...",
                    title: "Modificar carpeta",
                    ok: "Carpeta '{{data.nom}}' modificada correctamente",
                },
                delete: {
                    label: "Borra...",
                    check: "Esta seguro de que quiere seguir con esta acción?",
                    description: "Una vez borrado no se prodra recuperar",
                    ok: "Carpeta '{{data.nom}}' eliminada correctamente",
                }
			},
			restriccions: {
				 title: "Selecciona los usuarios que tendrán acceso a la carpeta (de entre los que ya tienen acceso al procedimiento)",
			     notEmpty: {
				 		message: "Se debe seleccionar al menos un usuario para crear la restricción"
				 }
			}
        },
        dada: {
            title: "valor",
            noRowsText: "No hay valores para este dato",
            grid: {
                valor: "Valor del dato",
            },
            mensajeToolbar: {
                permis: "No tienes permiso para gestionar los valores de este dato.",
                maxDades: "Este tipo de dato solo permite indicar un único valor.",
            },
            action: {
                new: {
                    label: "Añade valor para el dato",
                    ok: "El dato {{data.valor}} se ha creado correctamente",
                },
                update: {
                    ok: "El dato {{data.valor}} se ha modificado correctamente",
                },
                delete: {
                    ok: "El dato {{data.valor}} se ha eliminado correctamente",
                },
            },
        },
        metaDada: {
            title: "Meta-dato",
            plural: "Meta-datos",
            detail: {
                title: "Detalle del metadato",
                value: "Valores del metadato '{{metaDada}}'",
            },
            action: {
                activar: {
                    label: "Activa",
                    ok: "Meta-dato activado",
                },
                desactivar: {
                    label: "Desactiva",
                    ok: "Meta-dato desactivado",
                },
                new: {
                    label: "Nuevo Meta-dato",
                    ok: "Meta-dato creado correctamente",
                },
                update: {
                    ok: "Meta-dato modificado correctamente",
                },
                delete: {
                    ok: "Meta-dato eliminado correctamente",
                },
            },
        },
        registre: {
            grid: {
                extracte: "Extracto",
                nomAnnex: "Nombre del anexo",
                origenRegistreNumero: "Número de registro",
                data: "Fecha de registro",
                dataRecepcio: "Fecha de recepción",
                destiDescripcio: "Destino",
                interessats: "Interesados",
                dataExpedient: "Expediente creado el",
            },
            detall: {
                tipus: "Tipo",
                entrada: "Entrada",
                oficina: "Oficina",
                extracte: "Extracto",
                observacions: "Observaciones",
                identificador: "Num. origen",
                data: "Fecha origen",
                oficinaDescripcio: "Oficina origen",
                docFisica: "Documentación física",
                desti: "Órgano destino",
                refExterna: "Ref. externa",
                expedientNumero: "Num. expediente",
                procediment: "Procedimiento",
                llibre: "Libro",
                assumpte: "Tipo de asunto",
                idioma: "Idioma",
                assumpteCodi: "Código asunto",
                transport: "Transporte",
                transportNumero: "Num. transporte",
                origenRegistreNumero: "Num. origen",
                origenData: "Fecha origen",

                required: "Datos obligatorios",
                optional: "Datos opcionales",
                infoResumida: "Información de registro resumida",
                interessats: "Interesados",
                identifier: "Identificación",
                registre: "Información de registro",
                annexos: "Anexos",
            },
            justificant: {
                ntiFechaCaptura: "Fecha de captura (ENI)",
                ntiOrigen: "Origen (ENI)",
                ntiTipoDocumental: "Tipo documental (ENI)",
                uuid: "Identificador",
                titol: "Fichero",
                firmaTipus: "Tipo firma",
                firmaPerfil: "Perfil firma",
            }
        },
        notificacio: {
            title: "Notificación",
            tabs: {
                dades: "Datos",
                errors: "Errores",
            },
            detall: {
                title: "Detalles de la notificación",
                notificacioDades: "Datos de la notificación",
                notificacioDocument: "Documento de la notificación",
                error: "Se han producido errores enviando la notificación",
                fitxerNom: "Nombre del archivo",
                notificacioEstat: "Estado",
                createdDate: "Enviada el",
                entregaPostal: "Entrega postal",
                serveiTipusEnum: {
                    title: "Tipo de servicio",
                    NORMAL: "Normal",
                    URGENT: "Urgente",
                },
                notificacioIdentificador: "Identificador",
            },
            action: {
                update: {
                    ok: "La remesa {{data.assumpte}} se ha modificado correctamente",
                },
                actualitzarEstat: {
                    label: "Actualiza estado",
                    ok: "El estado ha sido actualizado",
                    massiveOk: "Se ha creado la ejecución masiva. Puede consultar su estado en el listado de acciones masivas.",
                },
                notificacioInteressat: {
                    label: "Envios",
                    title: "Envios",
                    ok: "",
                },
                justificant: {
                    label: "Justificante de envio",
                    ok: "Se ha descargado el justificant",
                },
                documentEnviat: {
                    label: "Documento enviado",
                    ok: "Se ha descargado el documento enviado",
                },
            },
        },
        notificacioInteressat: {
            tabs: {
                dades: "Datos",
                notif: "Notific@",
            },
            detall: {
                noEnviat: "No enviado a Notific@",
                title: "Detalle de envio",
                datat: "Datado",
                certificacio: "Justificante de recepción",
                enviament: "Datos del envio",
                interessat: "Datos del titular",
                representant: "Datos del destinatario",

                enviamentCertificacioData: "Fecha",
                enviamentCertificacioOrigen: "Origen",
                enviamentReferencia: "Referencia",
                entregaNif: "DEH NIF",
                classificacio: "DEH procedimiento",
                enviamentDatatEstat: {
                    title: "Estado",
                    ABSENT: "Ausente",
                    ADRESA_INCORRECTA: "Dirección incorrecta",
                    ANULADA: "Notificación incorrecta o errónea",
                    DESCONEGUT: "Desconocido",
                    ENTREGADA_OP: "Entregado al Operador Postal",
                    ENVIADA: "Enviada",
                    ENVIADA_AMB_ERRORS: "Enviada con errores",
                    ENVIADA_CI: "Enviado al centro de impresión",
                    ENVIADA_DEH: "Enviado a la DEH",
                    ENVIAMENT_PROGRAMAT: "Envío programado",
                    ENVIAT_SIR: "Enviada SIR",
                    ERROR_ENTREGA: "Error en el envío",
                    EXPIRADA: "Expirada",
                    EXTRAVIADA: "Extraviada",
                    FINALITZADA: "Finalizada",
                    FINALITZADA_AMB_ERRORS: "Finalizada con errores",
                    LLEGIDA: "Leida",
                    MORT: "Fallecido",
                    NOTIB_ENVIADA: "Enviada",
                    NOTIB_PENDENT: "Pendiente de enviar",
                    NOTIFICADA: "Notificada",
                    PENDENT: "Pendiente",
                    PENDENT_CIE: "Pendiente de entrega a CIE",
                    PENDENT_DEH: "Pendiente de entrega a DEH",
                    PENDENT_ENVIAMENT: "Pendiente de envío",
                    PENDENT_SEU: "Pendiente de Comparecencia",
                    PROCESSADA: "Procesada",
                    REBUTJADA: "Rehusada",
                    REGISTRADA: "Registrada",
                    SENSE_INFORMACIO: "Sin información",
                },
                registreEstat: "Estado de registro",
            },
            action: {
                ampliarPlac: {
                    label: "Amplia plazo...",
                    button: "Amplia plazo",
                    title: "Ampliación del plazo de los envíos de la remesa",
                    ok: "El plazo ha sido ampliado",
                },
                certificat: {
                    label: "Justificante de recepción",
                    ok: "El justificante de recepción se ha descargado correctamente",
                },
            },
        },
        publicacio: {
            title: "Publicación",
            detall: {
                title: "Detalle de la publicación",
                document: "Documento",
                enviatData: "Fecha de envio",
                estat: "Estado",
                tipus: "Tipo",
                assumpte: "Asunto",
                observacions: "Observaciones",
            },
            action: {
                update: {
                    ok: "La publicación {{data.assumpte}} se ha modificado correctamente",
                },
                delete: {
                    ok: "La publicación {{data.assumpte}} se ha eliminado correctamente",
                }
            },
        },
        documentVia: {
            tabs: {
                dades: "Datos",
                errors: "Errores",
            },
            alert: {
                reintentar: "Reintentar envío",
                enviament: "Se han producido errores al enviar el documento a viaFirma",
                processament: "Se han producido errores procesando la firma del documento",
                cancelat: "Se ha cancelado la firma",
            },
        },
        grup: {
            title: "Grupo",
            detail: {
                title: "Detalle del grupo",
            },
            grid: {
                default: "Por defecto",
            },
            action: {
                new: {
                    label: "Nuevo Grupo",
                    ok: "Grupo '{{data.codi}}' creado correctamente",
                },
                update: {
                    ok: "Grupo '{{data.codi}}' modificado correctamente",
                },
                delete: {
                    ok: "Grupo '{{data.codi}}' eliminado correctamente",
                    massive: {
                        check: "Eliminar grupos",
                        description: "¿Está seguro de que desea eliminar los {{num}} grupos seleccionados?",
                        ok: "Se han eliminado correctamente {{num}} grupos",
                        error: "Se ha producido un error al eliminar {{num}} grupos",
                    },
                },
                link: {
                    label: "Vincula grupo...",
                    button: "Vincula grupo",
                    title: "Vincular grupo",
                    ok: "Grupo vinculado",
                },
                unlink: {
                    label: "Desvincula",
                    ok: "Grupo desvinculado",
                },
                default: {
                    label: "Marca por defecto",
                    ok: "Grupo marcado como defecto",
                },
                undefault: {
                    label: "Quita por defecto",
                    ok: "Grupo desmarcado como predeterminado",
                },
            },
        },
        organGestor: {
            title: "Órgano Gestor",
            action: {
                update: {
                    ok: "Órgano Gestor '{{data.codi}}' eliminado correctamente",
                },
                actualitzar: {
                    title: "Predicción de sincronización",
                    label: "Actualiza órganos gestores de DIR3",
                    ok: "Los órganos están actualizados",
                    button: "Sincronizar",
                    tabs: {
                        empty: "Los órganos están actualizados",
                        firstSync: "Primera sincronización",
                        split: "Divisiones",
                        merge: "Fusiones",
                        subst: "Sustituciones",
                        change: "Cambios en atributos",
                        new: "Nuevos",
                        del: "Extintas",
                    },
                },
                vista: "Cambiar vista",
                pdf: "Descarga PDF",
            },
        },
        tipusDocumental: {
            title: "Tipo documental",
            action: {
                new: {
                    label: "Añade tipo documental",
                    ok: "Tipo documental '{{data.codi}}' creado correctamente",
                },
                update: {
                    ok: "Tipo documental '{{data.codi}}' modificado correctamente",
                },
                delete: {
                    ok: "Tipo documental '{{data.codi}}' eliminado correctamente",
                },
                activar: {
                    label: "Activa",
                    ok: "Tipo documental activado correctamente",
                },
                desactivar: {
                    label: "Desactiva",
                    ok: "Tipo documental desactivado correctamente",
                },
            },
        },
        metaExpedient: {
            title: "Procedimiento",
            columnes: {
                comu: "Común",
                directe: "Directo",
                grups: "Grupos",
                actiu: "Activo",
                estat: "Estado",
                elements: "Elementos",
            },
            detall: {
                elementsProc: "Gestión del procedimiento: {{nom}}",
                elementsServ: "Gestión del servicio: {{nom}}",
                expressioNumero: "Si no se especifica ninguna expresión se utilizará la siguiente por defecto: {{codi}}/{{seq}}/{{any}}",
                permisDirecte: "Un usuario administrador de la entidad puede modificar este valor.",
                responsable: "Puede cambiar el responsable de la firma",
                portafirmesResponsables: "Puede cambiar los responsables de la firma",
                regla: {
                    create: "Creada",
                    data: "Fecha de creación",
                    activa: "Activa",
                    nom: "Nombre",
                },
            },
            tabs: {
                dades: "Datos",
                estat: "Estado de revisión",

                metaDocument: "Tipos de documento",
                metaDada: "Metadatos",
                expedientEstat: "Estados",
                tasca: "Tareas",
                grup: "Grupos",
                carpeta: "Carpetas",
            },
            action: {
                new: {
                    label: "Nuevo procedimiento",
                    ok: "Procedimiento creado correctamente",
                },
                update: {
                    ok: "Procedimiento modificado correctamente",
                },
                delete: {
                    ok: "Procedimiento eliminado correctamente",
                },
                consultar: {
                    title: "Detalle del procedimiento",
                    label: "Consulta",
                    revisat: "Este procedimiento no se puede modificar ya que se encuentra en estado revisado.",
                },
                canviEstat: {
                    label: "Cambia el estado de revisión...",
                    button: "Cambiar estado",
                    title: "Cambiar estado de revisión",
                    ok: "Estado cambiado correctamente",
                },
                expedient: {
                    title: "Expedientes del procedimiento: {{nom}}",
                    label: "Expedientes",
                },
                regla: {
                    title: "Estado de la regla en Distribución",
                    label: "Regla de distribución",
                    create: {
                        label: "Crea regla en Distribución",
                        ok: "La regla con código '{{nom}}' se ha creado correctamente.",
                    },
                    active: {
                        label: "Activa regla en Distribución",
                        ok: "La regla con código '{{nom}}' se ha activado correctamente.",
                    },
                    desactive: {
                        label: "Desactiva regla en Distribución",
                        ok: "La regla con código '{{nom}}' se ha desactivado correctamente",
                    },
                },
                activar: {
                    label: "Activa",
                    ok: "Procedimiento activado correctamente",
                },
                desactivar: {
                    label: "Desactiva",
                    ok: "Procedimiento desactivado correctamente",
                },
                comment: {
                    ok: "Comentario añadido al procedimiento '{{data.metaExpedient.description}}'",
                },
                importRolsac: {
                    label: "Importa desde ROLSAC...",
                    title: "Importar procedimiento desde ROLSAC",
                },
                importFitxer: {
                    label: "Importa desde fichero...",
                    title: "Importar procedimiento",
                    ok: "Procedimiento importado correctamente",
                },
                export: {
                    ok: "Procedimiento exportado correctamente",
                },
                clonar: {
                    label: "Clona",
                    title: "Clonar procedimiento",
                    ok: "Nuevo procedimiento clonado: {{codi}}",
                },
                canviPendent: {
                    label: "Marca como pendiente de revisión",
                    ok: "Procedimiento marcado como pendiente de revisión",
                },
                canviDisseny: {
                    label: "Marca como proceso de diseño",
                    ok: "Procedimiento marcado como proceso de diseño",
                },
                actualize: {
                    label: "Actualiza desde ROLSAC...",
                    button: "Actualiza",
                    title: "Actualización de procedimientos",
                    description: "¿Desea actualizar los procedimientos con la información de ROLSAC?",
                    ok: "Procedimientos actualizados",
                    result: {
                        title: "Inicio del proceso de actualización de los procedimientos",
                        description: "Se han realizado '{{numOperacions}}' peticiones, se han modificado '{{numActualitzats}}' procedimientos y '{{numErrord}}' han dado error",
                        senseCanvi: "Sin cambios",
                    }
                }
            },
            alert: {
                pendentsRevisio: "Hay {{num}} procedimientos o servicios pendientes de revisar",
                errorPermisos: "Hay permisos incorrectos pendientes de revisar",
                toComu: "Al cambiar el tipo de procedimiento de NO COMÚN a COMÚN quedarán permisos incorrectos debido a que quedarán sin órgano.",
                toNoComu: "Al cambiar el tipo de procedimiento de COMÚN a NO COMÚN quedarán permisos incorrectos debido a que quedarán vinculados a un órgano.",
                permisos: "Es necesario revisar los permisos para eliminar estos permisos incorrectos y sustituirlos por los correctos, en caso necesario.",
            },
        },
        metaDocument: {
            title: "Tipo de documento",
            detail: {
                title: "Detalle del tipo de documento",
            },
            reservat: "Los documentos reservados NOTIB_JUSTIFICANT_RECEPCIO, REGISTRE_JUSTIFICANT_ENTRADA, NOTIFICACIO_MULTIPLE y OTROS solo pueden ser editados por un administrador.",
            tabs: {
                dades: "Datos",
                nti: "Datos NTI",
                portafirmes: "Firma con portafirmas",
                navegador: "Firma con navegador",
                viaFirma: "Firma con viaFirma",
                pinbal: "PINBAL",
            },
            action: {
                default: {
                    label: "Marca por defecto",
                    ok: "Tipo de documento marcado como defecto",
                },
                undefault: {
                    label: "Quita por defecto",
                    ok: "Tipo de documento desmarcado como predeterminado",
                },
                activar: {
                    label: "Activa",
                    ok: "Tipo de documento activado",
                },
                desactivar: {
                    label: "Desactiva",
                    ok: "Tipo de documento desactivado",
                },
                new: {
                    label: "Nuevo tipo de documento",
                    ok: "Tipo de documento creado correctamente",
                },
                update: {
                    ok: "Tipo de documento modificado correctamente",
                },
                delete: {
                    ok: "Tipo de documento eliminado correctamente",
                },
            },
        },
        expedientEstat: {
            title: "Estado del procedimiento",
            detail: {
                title: "Detalle del estado del procedimiento",
            },
            action: {
                new: {
                    label: "Nuevo estado",
                    ok: "Estado creado correctamente",
                },
                update: {
                    ok: "Estado modificado correctamente",
                },
                delete: {
                    ok: "Estado eliminado correctamente",
                },
            },
        },
        metaExpedientTasca: {
            title: "Tarea",
            detall: {
                title: "Detalle de la tarea",
                duracio: "Duración de la tarea en días naturales.",
                validacio: "Validaciones de la tarea: {{nom}}",
            },
            action: {
                activar: {
                    label: "Activa",
                    ok: "Tarea activada",
                },
                desactivar: {
                    label: "Desactiva",
                    ok: "Tarea desactivada",
                },
                new: {
                    label: "Nueva tarea",
                    ok: "Tarea creada correctamente",
                },
                update: {
                    ok: "Tarea modificada correctamente",
                },
                delete: {
                    ok: "Tarea eliminada correctamente",
                },
            },
        },
        metaExpedientTascaValidacio: {
            title: "Validación",
            detail: {
                title: "Detalle de la validación",
            },
            action: {
                activar: {
                    label: "Activa",
                    ok: "Validación activada",
                },
                desactivar: {
                    label: "Desactiva",
                    ok: "Validación desactivada",
                },
                new: {
                    label: "Nueva validación",
                    ok: "Validación creada correctamente",
                },
                update: {
                    ok: "Validación modificada correctamente",
                },
                delete: {
                    ok: "Validación eliminada correctamente",
                },
            },
        },
        domini: {
            title: "Dominio",
            action: {
                cleanCache: {
                    label: "Vacía la caché",
                    ok: "La caché se ha vaciado correctamente",
                },
                new: {
                    label: "Añade dominio",
                    ok: "Dominio creado correctamente",
                },
                update: {
                    ok: "Dominio modificado correctamente",
                },
                delete: {
                    ok: "Dominio eliminado correctamente",
                },
            },
        },
        entitat: {
            title: "Entidad",
            form: {
                temaClar: "Configuración para el tema claro",
                temaFosc: "Configuración para el tema oscuro",
            },
            action: {
                new: {
                    label: "Nueva entidad",
                    ok: "Entidad creada correctamente",
                },
                update: {
                    ok: "Entidad modificada correctamente",
                },
                delete: {
                    ok: "Entidad eliminada correctamente",
                },
                config: {
                    label: "Configura",
                },
                activar: {
                    label: "Activa",
                    ok: "Entidad activada",
                },
                desactivar: {
                    label: "Desactiva",
                    ok: "Entidad desactivada",
                },
            },
        },
        usuari: {
            actiu: "Activo",
            baixa: {
                info: "Dado de baja el {{data}} por {{usuari}}.\nMotivo: {{motiu}}",
            },
            action: {
                permisos: {
                    label: "Permisos",
                },
                simulador: {
                    label: "Simula permisos",
                },
                baixa: {
                    label: "Dar de baja",
                    title: "Dar de baja al usuario {{usuari}}",
                    button: "Dar de baja",
                    ok: "Usuario dado de baja",
                },
                alta: {
                    label: "Volver a dar de alta",
                    title: "Volver a dar de alta al usuario",
                    confirm: "¿Seguro que desea volver a dar de alta al usuario {{usuari}}? Podrá volver a iniciar sesión y recibir correos.",
                    ok: "Usuario dado de alta",
                },
            },
            simulador: {
                title: "Simulador de permisos: {{usuari}}",
                ajuda: "Simula la parte de permisos del listado de expedientes o de anotaciones de la interfaz moderna con la identidad del usuario (sus roles de Keycloak) y el rol elegido. Si no eliges ningún elemento, se muestra el alcance de cada vía en la entidad.",
                simular: "Simular",
                campObligatori: "Campo obligatorio",
                campsObligatoris: "Hay que informar los campos obligatorios antes de simular",
                noAplica: "No interviene con el rol {{rol}}.",
                discrepancia: "El desglose por vías no coincide con la consulta real del listado. El veredicto de arriba es el de la consulta real; hay que revisar el simulador.",
                veurePermisos: "Permisos ({{num}})",
                nombreObjectes_one: "{{count}} objeto con permiso",
                nombreObjectes_other: "{{count}} objetos con permiso",
                nombre: {
                    EXPEDIENT: "{{num}} expedientes",
                    ANOTACIO: "{{num}} anotaciones",
                },
                recurs: {
                    EXPEDIENT: "el expediente",
                    ANOTACIO: "la anotación",
                },
                veredicte: {
                    visible: "{{usuari}} con el rol {{rol}} VE {{recurs}} {{element}} en el listado",
                    noVisible: "{{usuari}} con el rol {{rol}} NO ve {{recurs}} {{element}} en el listado",
                    total: {
                        EXPEDIENT: "{{usuari}} con el rol {{rol}} ve {{num}} expedientes de la entidad {{entitat}}",
                        ANOTACIO: "{{usuari}} con el rol {{rol}} ve {{num}} anotaciones de la entidad {{entitat}}",
                    },
                    error: "La consulta real del listado ha fallado con esta identidad: {{error}}",
                },
                estat: {
                    requisits: {
                        OK: "Se cumple",
                        KO: "No se cumple",
                        NO_APLICA: "No aplica",
                        AVIS: "Aviso",
                    },
                    vies: {
                        OK: "Concede",
                        KO: "No concede",
                        NO_APLICA: "No aplica",
                        AVIS: "Aviso",
                    },
                    restriccions: {
                        OK: "Se cumple",
                        KO: "Lo excluye",
                        NO_APLICA: "No aplica",
                        AVIS: "Aviso",
                    },
                },
                seccio: {
                    requisits: {
                        titol: "Requisitos previos",
                        ajuda: "Condiciones para que el usuario pueda trabajar con el rol y para que las vías tengan efecto.",
                    },
                    vies: {
                        titol: "Vías de acceso",
                        ajuda: "Basta con que una vía conceda el acceso.",
                    },
                    restriccions: {
                        titol: "Restricciones",
                        ajuda: "Deben cumplirse todas las que aplican: si una falla, el elemento queda excluido aunque una vía lo conceda.",
                    },
                },
                parametre: {
                    procediment: "Procedimiento",
                    organ: "Órgano",
                    organExpedient: "Órgano del expediente",
                    grup: "Grupo",
                    entitat: "Entidad",
                    permis: "Permiso requerido",
                    desti: "Órgano destino",
                    estat: "Estado de revisión",
                    numero: "Filas",
                    comu: "Procedimiento común",
                    permisDirecte: "Exige permiso directo",
                    gestioGrups: "Gestión por grupos activa",
                    rol: "Rol",
                    esperades: "Filas esperadas",
                    actuals: "Filas actuales",
                    faltants: "Órganos que faltan",
                    sobrants: "Órganos que sobran",
                    duplicats: "Órganos repetidos",
                    altreProcediment: "Filas de otro procedimiento",
                    grupsProcediment: "Grupos del procedimiento",
                    comuAltraEntitat: "COMU en órganos de otras entidades",
                    grupsAmbPermis: "Grupos del procedimiento con permiso",
                },
                organpare: {
                    boto: "Regenerar organpare",
                    confirmTitol: "Regenerar la cadena de órganos",
                    confirm: "Se volverá a construir la cadena de órganos (organpare) del expediente {{element}} a partir de su órgano gestor actual y de sus órganos superiores. Puede cambiar los usuarios que lo ven por los permisos de pareja procedimiento-órgano y de procedimientos comunes. ¿Desea continuar?",
                    ok: "Cadena de órganos regenerada",
                },
                buit: {
                    generic: "(ninguno)",
                    grup: "(sin grupo)",
                    procediment: "(sin procedimiento)",
                    desti: "(sin órgano destino)",
                    organExpedient: "(sin órgano)",
                    estat: "(sin estado)",
                    grupsProcediment: "(ningún grupo vinculado)",
                },
                permisosObjecte: {
                    ENTITAT: "Permisos sobre la entidad",
                    ORGAN_CAPCALERA: "Permisos sobre el órgano seleccionado en la cabecera",
                    ORGANS_FALTANTS: "Permisos sobre los órganos que faltan en la cadena",
                    PROCEDIMENT: "Permisos sobre el procedimiento",
                    PROCEDIMENTS: "Permisos sobre los procedimientos de la vía",
                    PARELLES_CADENA: "Permisos sobre las parejas procedimiento-órgano de la cadena del expediente",
                    PARELLES: "Permisos sobre las parejas procedimiento-órgano de la vía",
                    ORGANS_CADENA: "Permisos sobre los órganos de la cadena del expediente",
                    ORGANS_COMU: "Permisos sobre los órganos con procedimientos comunes",
                    GRUP_EXPEDIENT: "Permisos sobre el grupo del expediente",
                    GRUPS: "Permisos sobre los grupos de la vía",
                    PROCEDIMENT_I_PARELLES: "Permisos sobre el procedimiento y las parejas procedimiento-órgano",
                    ORGANS_PROCEDIMENT: "Permisos sobre el órgano del procedimiento y sus superiores",
                    PARELLES_PROCEDIMENT: "Permisos sobre las parejas procedimiento-órgano del procedimiento",
                    ORGANS_COMU_ENTITAT: "Permisos COMU o ADM_COMU sobre órganos de la entidad",
                    GRUPS_PROCEDIMENT: "Permisos sobre los grupos vinculados al procedimiento",
                    GRUP_ANOTACIO: "Permisos sobre el grupo de la anotación",
                },
                permisosRequerits: {
                    tots: "Se necesitan: {{permisos}}",
                    algun: "Basta con uno: {{permisos}}",
                },
                resum: {
                    visible: "Tiene acceso por: {{vies}}.",
                    capVia: "Ninguna vía le concede el acceso.",
                    exclosa: "Tiene acceso por: {{vies}}; pero lo excluye: {{restriccions}}.",
                    requisits: "Además, no se cumplen requisitos previos: {{requisits}}.",
                },
                totals: {
                    EXPEDIENT: "Expedientes de la entidad: {{entitat}} · Concedidos por alguna vía: {{vies}} · Visibles (tras las restricciones): {{visibles}}",
                    ANOTACIO: "Anotaciones de la entidad: {{entitat}} · Concedidas por alguna vía: {{vies}} · Visibles (tras las restricciones): {{visibles}}",
                },
                exclosos: {
                    EXPEDIENT_one: "Excluye {{count}} expediente que alguna vía concede",
                    EXPEDIENT_other: "Excluye {{count}} expedientes que alguna vía concede",
                    ANOTACIO_one: "Excluye {{count}} anotación que alguna vía concede",
                    ANOTACIO_other: "Excluye {{count}} anotaciones que alguna vía concede",
                },
                comprovacio: {
                    ROL_KEYCLOAK: {
                        titol: "Rol asignado en Keycloak",
                        descripcio: "El usuario debe tener el rol en Keycloak (el rol Usuario lo añade la aplicación a todos).",
                        suggeriment: "Asignad el rol al usuario en Keycloak.",
                    },
                    PERMIS_ENTITAT: {
                        titol: "Permiso sobre la entidad",
                        descripcio: "Para poder elegir este rol en la cabecera, el usuario o uno de sus roles necesita el permiso indicado sobre la entidad.",
                        suggeriment: "Dad el permiso requerido sobre la entidad al usuario o a uno de sus roles.",
                    },
                    ORGAN_CAPCALERA: {
                        titol: "Órgano seleccionable en la cabecera",
                        descripcio: "Con este rol, el órgano debe aparecer en la cabecera: hace falta el permiso indicado directamente sobre el órgano.",
                        suggeriment: "Dad el permiso requerido sobre el órgano al usuario o a uno de sus roles.",
                    },
                    EXPEDIENT_ORGANPARE: {
                        titol: "Cadena de órganos del expediente (organpare)",
                        descripcio: "Compara las filas de IPA_EXPEDIENT_ORGANPARE con la cadena actual de órganos (el órgano del expediente y sus superiores). Las vías 3 y 4 del rol Usuario solo ven el expediente a través de estas filas. En los permisos se muestran los que tiene el usuario sobre los órganos que faltan.",
                        suggeriment: "Regenerad la cadena de órganos del expediente. Se construye con la jerarquía actual: tras una reestructuración DIR3 puede diferir de la del día de creación.",
                    },
                    ANOTACIO_PROCEDIMENT: {
                        titol: "Procedimiento asignado a la anotación",
                        descripcio: "Con este rol las anotaciones se filtran por procedimiento: una anotación sin procedimiento no aparece.",
                        suggeriment: "Asignad un procedimiento a la anotación.",
                    },
                    PROCEDIMENT_ACTIU: {
                        titol: "Procedimiento activo",
                        descripcio: "Solo cuentan los procedimientos activos.",
                        suggeriment: "Activad el procedimiento.",
                    },
                    PROCEDIMENT_REVISAT: {
                        titol: "Procedimiento revisado",
                        descripcio: "Con la revisión de procedimientos activada, solo cuentan los procedimientos en estado REVISAT.",
                        suggeriment: "Revisad el procedimiento.",
                    },
                    EXP_ADMIN_ENTITAT: {
                        titol: "Administrador de entidad",
                        descripcio: "Con este rol se ven todos los expedientes de la entidad: no se aplica ninguna vía ni restricción.",
                        suggeriment: "Comprobad el permiso sobre la entidad y que el expediente no esté borrado.",
                    },
                    EXP_VIA1_PROCEDIMENT: {
                        titol: "Vía 1 · Procedimiento",
                        descripcio: "Permiso de lectura (READ) sobre el procedimiento del expediente.",
                        suggeriment: "Dad READ sobre el procedimiento al usuario o a uno de sus roles.",
                    },
                    EXP_VIA2_ORGAN: {
                        titol: "Vía 2 · Órgano de cabecera",
                        descripcio: "El órgano del expediente es el órgano seleccionado en la cabecera o uno de sus descendientes.",
                        suggeriment: "Seleccionad en la cabecera un órgano que incluya el órgano del expediente.",
                    },
                    EXP_VIA3_PARELLA: {
                        titol: "Vía 3 · Pareja procedimiento-órgano",
                        descripcio: "READ sobre la pareja procedimiento-órgano de algún órgano de la cadena del expediente (organpare).",
                        suggeriment: "Dad READ sobre la pareja procedimiento-órgano al usuario o a uno de sus roles.",
                    },
                    EXP_VIA4_COMUNS: {
                        titol: "Vía 4 · Procedimientos comunes por órgano",
                        descripcio: "Si el procedimiento es común, COMU y READ (los dos) sobre algún órgano de la cadena del expediente (organpare).",
                        suggeriment: "Dad COMU y READ sobre el órgano o un ascendiente al usuario o a uno de sus roles.",
                        suggerimentVariant: {
                            NO_COMU: "El procedimiento no es común: esta vía no puede dar acceso.",
                        },
                    },
                    EXP_VIA5_GRUP: {
                        titol: "Vía 5 · Grupo",
                        descripcio: "READ sobre el grupo del expediente, solo si el procedimiento no exige permiso directo.",
                        suggeriment: "Dad READ sobre el grupo del expediente o, si el procedimiento exige permiso directo, sobre el procedimiento.",
                        suggerimentVariant: {
                            SENSE_GRUP: "El expediente no tiene grupo: esta vía no puede dar acceso.",
                            PERMIS_DIRECTE: "El procedimiento exige permiso directo: el grupo no da acceso; hace falta permiso sobre el procedimiento.",
                        },
                    },
                    EXP_RESTRICCIO_PERMIS_DIRECTE: {
                        titol: "Restricción A · Permiso directo",
                        descripcio: "Si el procedimiento exige permiso directo, hace falta READ sobre el procedimiento o sobre la pareja procedimiento-órgano: el permiso sobre el órgano no basta.",
                        suggeriment: "Dad READ directamente sobre el procedimiento o sobre la pareja procedimiento-órgano.",
                    },
                    EXP_RESTRICCIO_ORGANS: {
                        titol: "Restricción B · Órgano del expediente",
                        descripcio: "El órgano del expediente debe ser el órgano seleccionado en la cabecera o uno de sus descendientes.",
                        suggeriment: "Seleccionad en la cabecera un órgano que incluya el órgano del expediente.",
                    },
                    EXP_RESTRICCIO_GRUPS: {
                        titol: "Restricción C · Grupo",
                        descripcio: "Se aplica a todas las vías: aunque el usuario tenga acceso por otra vía, si el expediente tiene grupo hace falta READ sobre ese grupo.",
                        suggeriment: "Dad READ sobre el grupo del expediente al usuario o a uno de sus roles.",
                    },
                    ANO_ADMIN_ENTITAT: {
                        titol: "Administrador de entidad",
                        descripcio: "Con este rol se ven todas las anotaciones de la entidad, también las que no tienen procedimiento.",
                        suggeriment: "Comprobad el permiso sobre la entidad.",
                    },
                    ANO_ROL_SENSE_LLISTAT: {
                        titol: "Rol sin listado de anotaciones",
                        descripcio: "El listado de anotaciones no contempla este rol.",
                        suggeriment: "Simulad con otro rol.",
                    },
                    ANO_ORGAN_DESTI: {
                        titol: "Órgano destino del registro",
                        descripcio: "El órgano destino del registro debe ser el órgano seleccionado en la cabecera o uno de sus descendientes.",
                        suggeriment: "Seleccionad en la cabecera un órgano que incluya el órgano destino de la anotación.",
                    },
                    ANO_PROCEDIMENTS_ORGAN: {
                        titol: "Procedimientos del órgano",
                        descripcio: "El procedimiento de la anotación debe pertenecer al órgano seleccionado en la cabecera o a sus descendientes.",
                        suggeriment: "Seleccionad en la cabecera un órgano que incluya el procedimiento de la anotación.",
                    },
                    ANO_VIA1_PROCEDIMENT: {
                        titol: "Vía 1 · Procedimiento",
                        descripcio: "Permiso de creación o modificación (CREATE o WRITE) sobre el procedimiento.",
                        suggeriment: "Dad CREATE o WRITE sobre el procedimiento al usuario o a uno de sus roles.",
                    },
                    ANO_VIA2_ORGAN: {
                        titol: "Vía 2 · Órgano",
                        descripcio: "CREATE o WRITE sobre el órgano vigente del procedimiento o uno de sus ascendientes.",
                        suggeriment: "Dad CREATE o WRITE sobre el órgano del procedimiento o un ascendiente.",
                        suggerimentVariant: {
                            COMU: "El procedimiento es común (sin órgano gestor): esta vía no puede dar acceso.",
                        },
                    },
                    ANO_VIA3_PARELLA: {
                        titol: "Vía 3 · Pareja procedimiento-órgano",
                        descripcio: "CREATE o WRITE sobre una pareja procedimiento-órgano de un procedimiento común.",
                        suggeriment: "Dad CREATE o WRITE sobre la pareja procedimiento-órgano.",
                        suggerimentVariant: {
                            NO_COMU: "El procedimiento no es común: esta vía no puede dar acceso.",
                        },
                    },
                    ANO_VIA4_COMUNS: {
                        titol: "Vía 4 · Procedimientos comunes",
                        descripcio: "Si el procedimiento es común: COMU junto con CREATE o WRITE, o bien ADM_COMU, sobre cualquier órgano.",
                        suggeriment: "Dad COMU y CREATE o WRITE (o ADM_COMU) sobre un órgano.",
                        suggerimentVariant: {
                            NO_COMU: "El procedimiento no es común: esta vía no puede dar acceso.",
                        },
                    },
                    ANO_VIA5_GRUP: {
                        titol: "Vía 5 · Grupo",
                        descripcio: "READ sobre algún grupo del procedimiento (si no exige permiso directo) y, si el procedimiento gestiona por grupos, también sobre el grupo de la anotación.",
                        suggeriment: "Dad READ sobre un grupo vinculado al procedimiento.",
                        suggerimentVariant: {
                            PERMIS_DIRECTE: "El procedimiento exige permiso directo: el grupo no da acceso; hace falta permiso sobre el procedimiento.",
                            SENSE_GRUPS_PROCEDIMENT: "El procedimiento no tiene grupos vinculados: esta vía no puede dar acceso.",
                            SENSE_PERMIS_GRUPS_PROCEDIMENT: "Dad READ sobre algún grupo del procedimiento ({{grupsProcediment}}) al usuario o a uno de sus roles.",
                            SENSE_GRUP_ANOTACIO: "La anotación no tiene grupo: asignadle un grupo del procedimiento sobre el que el usuario tenga permiso ({{grupsAmbPermis}}).",
                            GRUP_ANOTACIO_SENSE_PERMIS: "Dad READ sobre el grupo de la anotación ({{grup}}) al usuario o a uno de sus roles.",
                        },
                    },
                    ANO_RESTRICCIO_GRUPS: {
                        titol: "Restricción · Gestión por grupos",
                        descripcio: "Se aplica a todas las vías: aunque el usuario tenga acceso al procedimiento por otra vía, si el procedimiento gestiona por grupos hace falta READ sobre el grupo de la anotación.",
                        suggeriment: "Dad READ sobre el grupo de la anotación al usuario o a uno de sus roles.",
                        suggerimentVariant: {
                            SENSE_GRUP: "La anotación no tiene grupo asignado y el procedimiento gestiona por grupos: solo la ven los administradores. Asignadle uno de los grupos del procedimiento ({{grupsProcediment}}).",
                            SENSE_GRUP_NI_GRUPS: "La anotación no tiene grupo asignado y el procedimiento gestiona por grupos pero no tiene ninguno vinculado: solo la ven los administradores. Vinculad un grupo al procedimiento y asignadlo a la anotación.",
                        },
                    },
                },
            },
            permisos: {
                title: "Permisos del usuario {{usuari}}",
                ajuda: "Se muestran los permisos tal como están asignados, directamente al usuario o a alguno de sus roles. No se calculan los permisos heredados (por ejemplo, de los órganos superiores).",
                rolsError: "No se han podido consultar los roles del usuario: solo se muestran los permisos asignados directamente.",
                senseEntitats: "El usuario no tiene ningún permiso asignado.",
                buit: "No hay permisos.",
                capcalera: {
                    codi: "Código",
                    nom: "Nombre",
                    nif: "NIF",
                    email: "Correo electrónico",
                    rols: "Roles",
                },
                entitat: {
                    administrador: "Administrador de la entidad",
                    administradorLectura: "Administrador de la entidad (lectura)",
                    usuari: "Usuario de la entidad",
                    numPermisos: "{{num}} permisos sobre objetos",
                },
                tipus: {
                    ENTITY: "Entidad",
                    GRUP: "Grupos",
                    ORGAN: "Órganos gestores",
                    MET_EXP_ORG: "Procedimientos por órgano gestor",
                    MET_NOD: "Procedimientos",
                },
                columna: {
                    tipus: "Tipo",
                    objecte: "Objeto",
                    organ: "Órgano gestor",
                    origen: "Origen",
                    permisos: "Permisos",
                },
                origen: {
                    directe: "Directo",
                    rol: "Rol: {{rol}}",
                },
                permis: {
                    READ: "Consulta",
                    WRITE: "Modificación",
                    CREATE: "Creación",
                    DELETE: "Eliminación",
                    ADMINISTRATION: "Administración",
                    STATISTICS: "Estadísticas",
                    COMU: "Procedimientos comunes",
                    ADM_COMU: "Administración de comunes",
                    DISSENY: "Diseño",
                    ADMINISTRATION_READ: "Administración (lectura)",
                },
                orfes: {
                    title: "Permisos sobre objetos borrados",
                    ajuda: "Estos permisos hacen referencia a objetos que ya no existen. Se pueden revocar para hacer limpieza, también los asignados a un rol.",
                },
                revocar: {
                    label: "Revocar",
                    title: "Revocar permiso",
                    confirm: "¿Seguro que desea revocar todos los permisos de '{{sid}}' sobre '{{objecte}}'?",
                    ok: "Permiso revocado",
                    noRevocable: "Permiso asignado a un rol: afecta a todos los usuarios con este rol y no se puede revocar desde aquí",
                },
            },
        },
        avis: {
            title: "Aviso",
            action: {
                new: {
                    label: "Nuevo aviso",
                    ok: "Aviso creado correctamente",
                },
                update: {
                    ok: "Aviso modificado correctamente",
                },
                delete: {
                    ok: "Aviso eliminado correctamente",
                },
                activar: {
                    label: "Activa",
                    ok: "Aviso activado",
                },
                desactivar: {
                    label: "Desactiva",
                    ok: "Aviso desactivado",
                },
            },
        },
        pinbalServei: {
            title: "Servicio Pinbal",
            action: {
                new: {
                    label: "Nuevo servicio PINBAL",
                    ok: "Servicio PINBAL dado de alta correctamente",
                },
                update: {
                    ok: "Servicio Pinbal modificado correctamente",
                },
            },
        },
        fluxFirmaUsuari: {
            title: "Flujo de firma",
            destinataris: {
                obligatori: "obligatorio",
            },
            action: {
                new: {
                    label: "Nuevo flujo de firma",
                    title: "Crear nuevo flujo de firma",
                    ok: "El flujo de firma se ha creado correctamente",
                },
                update: {
                    title: "Modificar flujo de firma",
                    ok: "El flujo de firma se ha modificado correctamente",
                },
                delete: {
                    ok: "El flujo de firma se ha borrado correctamente",
                },
                error: "No se ha podido completar la operación sobre el flujo de firma",
            },
        },
        urlInstruccio: {
            title: "URL de instrucción",
            detall: {
                url: "Formatos disponibles:\n - http://URL.es/alegar/[ENI]",
            },
            action: {
                new: {
                    label: "Nueva URL de instrucción",
                    ok: "URL creada correctamente",
                },
                update: {
                    ok: "URL modificada correctamente",
                },
                delete: {
                    ok: "URL eliminada correctamente",
                },
            },
        },
        propietats: {
            title: "Propiedad",
            empty: "No se han encontrado propiedades",
            noEditable: 'No editable: el valor se define en los ficheros de propiedades del servidor',
            action: {
                sync: {
                    label: "Sincroniza con JBoss",
                    ok: "Las propiedades se han sincronizado correctamente",
                },
                new: {
                    label: "Añade conf. específica",
                    ok: "La propiedad se ha creado correctamente",
                },
                update: {
                    ok: "La propiedad se ha modificado correctamente",
                },
                delete: {
                    ok: "La propiedad se ha eliminado correctamente",
                },
            }
        },
        exception: {
            action: {
                detail: {
                    title: "Detalles de la excepción",
                }
            }
        },
        integracio: {
            action: {
                detail: {
                    title: "Detalles de la comunicación con la integración",
                },
                diagnostic: {
                    title: "Diagnóstico",
                    label: "Repite diagnóstico",
                },
                diagnosticAll: {
                    title: "Diagnóstico de los sistemas externos",
                    label: "Diagnóstico",
                },
                reiniciar: {
                    label: "Reinicia plugin",
                    ok: "El plugin con código '{{nom}}' se ha reiniciado correctamente",
                },
                reiniciarAll: {
                    label: "Reinicia todos",
                    ok: "Los plugins se han reiniciado correctamente",
                },
            }
        },
        sistema: {
            detail: {
                sistemaOperatiu: "Sistema operativo",
                arquitectura: "Arquitectura",
                processadors: "Procesadores",
                jbossVersion: "Versión de JBoss",
                applicationServerInfo: "Información del servidor de aplicaciones",
                tempsFuncionant: "Tiempo en funcionamiento",
                jvmMemory: "Máquina virtual de Java",
                disksUsage: "Disco y CPU",
            },
            tabs: {
                sistema: "Sistema",
                fils: "Hilos de ejecución",
                tasques: "Tareas en segundo plano",
            },
            action: {
                restart: {
                    label: "Reinicia",
                    ok: "La tarea se ha reiniciado correctamente",
                },
                restartAll: {
                    label: "Reinicia seleccionadas",
                    ok: "Las tareas se han reiniciado correctamente",
                },
            }
        },
        permision: {
            title: "Permisos",
            errorPermisosTitle: "Permisos erróneos",
            grid: {
                organGestor: "Órgano gestor",
                principal: "Tipo",
                sid: "Principal",
                create: "Creación",
                read: "Consulta",
                write: "Modificación",
                delete: "Eliminación",
                estadistic: "Estadísticas",
            },
            tabs: {
                expedient: "Gestión de expedientes",
                admin: "Administración y diseño",
            },
            help: {
                read: "Consultar expedientes del órgano gestor actual.",
                create: "Crear expedientes del órgano gestor actual.",
                write: "Modificar expedientes del órgano gestor actual.",
                delete: "Eliminar expedientes del órgano gestor actual.",
                procedimentsComuns: "Puede ver expedientes de procedimientos sin órgano gestor (comunes).",
                admin: "Puede administrar expedientes del órgano gestor actual.",
                adminComuns: "Puede administrar expedientes de procedimientos sin órgano gestor (comunes).",
                disseny: "Puede diseñar procedimientos de este órgano gestor (e hijos).",
            },
            action: {
                new: {
                    label: "Nuevo permiso",
                    title: "Crear nuevo permiso",
                    ok: "El permiso para '{{data.principal}} {{data.sid}}' se ha creado correctamente",
                },
                update: {
                    title: "Modifica permiso",
                    ok: "El permiso para '{{data.principal}} {{data.sid}}' se ha modificado correctamente",
                },
                delete: {
                    check: "¿Está seguro de que desea continuar con esta acción?",
                    description: "Una vez eliminada, no se podrá recuperar",
                    ok: "El permiso para '{{data.principal}} {{data.sid}}' se ha eliminado correctamente",
                },
            },
        },
        user: {
            options: {
                lastConnection: "Fecha y hora de la última conexión del usuario",
                darreraConnexio: "Última conexión:",
                perfil: "Mi perfil",
                manual: "Manual de Usuario",
                manualAdmin: "Manual de los Administradores",
                logout: "Desconecta",
                noOrgans: "Ningún órgano gestor asignado",
            },
            menu: {
                title: "Menú",

                inici: "Inicio",
                alertes: "Alertas de expedientes",
                entitat: "Entidades",
                expedient: "Expedientes",
                monitoritzar: "Monitorizar",
                integracions: "Integraciones",
                excepcions: "Excepciones",
                monitor: "Monitor del sistema",

                config: "Configuración",
                props: "Propiedades de configuración",
                pinbal: "Servicios PINBAL",
                segonPla: "Reiniciar tareas en segundo plano...",
                plugins: "Reinicia plugins...",
                avisos: "Avisos",
                usuaris: "Usuarios",
                backVersio: "Interfaz clásica",

                anotacions: "Anotaciones",
                procediments: "Procedimientos y servicios",
                procedimentsTitle: "Procedimientos y servicios",
                procedimentsRevisorTitle: "Revisión de procedimientos y servicios",
                procedimentPermis: "Permisos del procedimiento: {{nom}}",
                grups: "Grupos",
                grupPermis: "Permisos del grupo",
                revisar: "Revisión de procedimientos y servicios",
                tasca: "Tareas",
                flux: "Flujos de firma",

                consultar: "Consulta",
                continguts: "Contenidos",
                dadesEstadistiques: "Datos estadisticos",
                portafib: "Documentos enviados a Portafib",
                notib: "Remesas enviadas a Notib",
                pinbalEnviades: "Consultas enviadas a PINBAL",
                assignacio: "Asignación de tareas",
                pendents: "Expedientes pendientes de distribución",
                comunicades: "Anotaciones comunicadas",

                documentDada: "Metadatos del tipo de documento: {{nom}}",
                nti: "Tipos documentales NTI",
                dominis: "Dominios",
                organs: "Órganos gestores",
                organPermis: "Permisos del órgano gestor: {{nom}}",
                url: "URLs instrucción",
                permisos: "Permisos de la entidad",
            },
            massive: {
                title: "Acción masiva",
                portafirmes: "Envía documentos al portafirmas",
                firmar: "Firma documentos desde el navegador",
                marcar: "Marca como definitivos",
                estat: "Cambio de estado de expedientes",
                tancar: "Cierre de expedientes",
                custodiar: "Custodia elementos pendientes",
                csv: "Copia enlace CSV",
                anexos: "Adjunta anexos pendientes de anotaciones aceptadas",
                anotacio: "Actualiza el estado de las anotaciones en Distribución",
                prioritat: "Cambia la prioridad de expedientes"
            },
            action: {
                massives: {
                    label: "Consulta acciones masivas",
                    grid: {
                        elements: "Elementos",
                        progres: "Progreso",
                        activaRefresc: "Activa refresco cada 10s",
                        desactivaRefresc: "Desactiva refresco cada 10s",
                    },
                    detail: "Detalle de la acción masiva: {{tipus}}",
                    ok: "El documento se ha descargado correctamente",
                    pending: "Este elemento se está procesando actualmente",
                    cancelar: {
                        label: "Cancela la ejecución masiva",
                        title: "Cancelar la ejecución masiva",
                        confirm: "¿Seguro que desea cancelar esta ejecución masiva? Si está en curso, el elemento que se está procesando terminará y el resto quedarán cancelados.",
                        ok: "La ejecución masiva se ha cancelado",
                        sollicitadaOk: "Se ha solicitado la cancelación. El elemento que se está procesando terminará y el resto quedarán cancelados.",
                        sollicitada: "Cancelando…",
                        noCancelable: "Las exportaciones y el movimiento entre expedientes no se pueden cancelar: se ejecutan de una sola vez y detenerlas a medias dejaría datos incoherentes.",
                    },
                },
            },
            perfil: {
                title: "Mi perfil",
                ok: "Los datos del usuario '{{nom}}' se han modificado correctamente",
                dades: "Datos de usuario",
                correu: "Envio de correos",
                generic: "Configuración genérica",
                column: "Configuración de columnas del listado de expedientes",
                vista: "Configuración vista de documentos de expedientes",
                moure: "Configuración vista destino al mover documentos",
                interficie: "Interfaz por defecto",
                tema: "Personalización del tema",
                foscor: "Nivel de tema oscuro",
                colorPrincipal: "Color principal",
                colorSecundari: "Color secundario",
                colorReset: "Por defecto"
            }
        },
        alert: {
            titleExpedient: "Errores de validación del expediente",
            titleDocument: "Errores de validación del documento",
            action: {
                read: {
                    label: "Marca como leído",
                    title: "Alertas del expediente",
                    ok: "La alerta se ha marcado como leida",
                    massiveOk: "Las alertas se han marcado como leídas",
                },
            },
            errors: {
                altresErrors: ", y otros {{restants}} errores de validación.",
                unAltreError: ", y otro error de validación.",
                metaDada: "Faltan los siguientes datos:",
                metaDocument: "Faltan los siguientes documentos:",
                metaNode: "Existen documentos sin un tipo de documento asignado",
                noFinalitzades: "Existen notificaciones con un estado que no es final",
                interessatObligatori: "Falta informar un interesado",
            },
        },
        alertaExpedient: {
            estat: {
                llegida: "Leída",
                noLlegida: "No leída",
            },
            detail: {
                title: "Detalle de la alerta",
                obrirExpedient: "Abrir el expediente",
            },
        },
        inici: {
            title: "Inicio",
            buit: "Todavía no hay ningún indicador disponible.",
            error: "No se han podido cargar los indicadores.",
            indicadors: "Indicadores",
            noDisponible: "No disponible",
            tempsEsgotat: "Tarda demasiado en calcularse",
            deTotal: "de {{total}}",
            errorLlistes: "No se han podido cargar las listas.",
            veureTot: "Ver todo",
            llistaBuida: "No hay ningún elemento.",
            llistaError: "No se ha podido cargar esta lista.",
            llistaTempsEsgotat: "Esta lista tarda demasiado en calcularse. Vuelve a intentarlo más tarde.",
            estatIntegracio: { OK: "Correcta", ERROR: "Error" },
            columna: {
                tasca: "Tarea",
                expedient: "Expediente",
                dataLimit: "Fecha límite",
                numero: "Número",
                titol: "Título",
                procediment: "Procedimiento",
                dataCreacio: "Creación",
                responsables: "Responsables",
                darreraActivitat: "Última actividad",
                data: "Fecha",
                integracio: "Integración",
                descripcio: "Descripción",
                estat: "Estado",
                darreraOcurrencia: "Última vez",
                tipus: "Tipo",
                missatge: "Mensaje",
                ocurrencies: "Veces",
                autor: "Autor",
                comentari: "Comentario",
                codi: "Código",
                nom: "Nombre",
                organ: "Órgano gestor",
                darreraModificacio: "Modificación",
                darrerComentari: "Último comentario",
            },
            llista: {
                TASQUES_PER_DATA_LIMIT: { titol: "Tareas pendientes por fecha límite", descripcio: "Tareas pendientes en las que participas, de la fecha límite más antigua a la más reciente." },
                EXPEDIENTS_LLESTOS_TANCAR: { titol: "Expedientes más antiguos que se podrían cerrar", descripcio: "Estos expedientes superan las validaciones para poder cerrarse." },
                TASQUES_SENSE_ACTIVITAT: { titol: "Tareas sin actividad", descripcio: "Tareas sin cambios ni comentarios en los últimos {{dies}} días." },
                DARRERES_INTEGRACIONS: { titol: "Últimas integraciones", descripcio: "Últimas llamadas a sistemas externos, correctas o con error." },
                DARRERES_EXCEPCIONS: { titol: "Últimas excepciones", descripcio: "Excepciones registradas más recientemente (las repetidas en menos de {{minuts}} min. aparecen agrupadas).", descripcioSenseMinuts: "Excepciones registradas más recientemente." },
                DARRERS_COMENTARIS: { titol: "Últimos comentarios de procedimientos o servicios", descripcio: "Comentarios más recientes de los procedimientos o servicios que puedes consultar." },
                PROCEDIMENTS_PENDENTS_REVISIO: { titol: "Procedimientos o servicios pendientes de revisión", descripcio: "Procedimientos o servicios que llevan más tiempo esperando la revisión." },
                PROCEDIMENTS_REBUTJATS: { titol: "Procedimientos o servicios rechazados", descripcio: "Procedimientos o servicios rechazados más recientemente, con el último comentario." },
            },
            indicador: {
                EXPEDIENTS_AGAFATS: { titol: "Expedientes cogidos por mí", descripcio: "Expedientes abiertos que tienes cogidos." },
                EXPEDIENTS_ANTICS: { titol: "Expedientes antiguos", descripcio: "Expedientes abiertos creados hace más de {{dies}} días." },
                EXPEDIENTS_OBERTS: { titol: "Expedientes abiertos", descripcio: "Expedientes abiertos que puedes consultar." },
                EXPEDIENTS_TANCATS_RECENTS: { titol: "Expedientes cerrados recientemente", descripcio: "Expedientes cerrados en los últimos {{dies}} días." },
                ALERTES_NO_LLEGIDES: { titol: "Alertas no leídas", descripcio: "Alertas pendientes de leer de los expedientes que puedes consultar." },
                ANOTACIONS_PENDENTS: { titol: "Anotaciones pendientes", descripcio: "Anotaciones de registro pendientes de procesar." },
                TASQUES_EN_CURS: { titol: "Tareas en curso", descripcio: "Tareas iniciadas o cogidas en las que participas (responsable, delegado u observador)." },
                TASQUES_PENDENTS: { titol: "Tareas pendientes", descripcio: "Tareas por iniciar en las que participas (responsable, delegado u observador)." },
                TASQUES_VENCIMENT_PROPER: { titol: "Tareas con vencimiento próximo", descripcio: "Tareas pendientes que vencen en los próximos {{dies}} días." },
                TASQUES_FORA_TERMINI: { titol: "Tareas fuera de plazo", descripcio: "Tareas pendientes o en curso, con la fecha límite vencida." },
                TASQUES_SENSE_ACTIVITAT: { titol: "Tareas sin actividad", descripcio: "Tareas sin cambios ni comentarios en los últimos {{dies}} días." },
                PROCEDIMENTS_PENDENTS_REVISIO: { titol: "Procedimientos o servicios pendientes de revisión", descripcio: "Procedimientos o servicios en estado de revisión." },
                PROCEDIMENTS_EN_DISSENY: { titol: "Procedimientos o servicios en diseño", descripcio: "Procedimientos o servicios en estado de diseño." },
                PROCEDIMENTS_REBUTJATS: { titol: "Procedimientos o servicios rechazados", descripcio: "Procedimientos o servicios rechazados pendientes de corregir." },
                PROCEDIMENTS_REVISATS: { titol: "Procedimientos o servicios revisados", descripcio: "Procedimientos o servicios revisados y aprobados." },
                PROCEDIMENTS_ACTIUS: { titol: "Procedimientos o servicios activos", descripcio: "Procedimientos o servicios revisados y activos de la entidad." },
                PROCEDIMENTS_INACTIUS: { titol: "Procedimientos o servicios inactivos", descripcio: "Procedimientos o servicios no activos o en proceso de diseño o revisión." },
                INTEGRACIONS_ERROR: { titol: "Errores de integración (24 h)", descripcio: "Llamadas a sistemas externos con error en las últimas 24 horas." },
                EXCEPCIONS: { titol: "Excepciones (24 h)", descripcio: "Excepciones registradas con alguna aparición en las últimas 24 horas." },
                MEMORIA_LLIURE: { titol: "Memoria libre", descripcio: "Memoria libre de la máquina virtual Java del servidor que ha respondido." },
                DISC_LLIURE: { titol: "Disco libre", descripcio: "Espacio libre del disco principal del servidor que ha respondido." },
            },
        },
        sitemap: {
            title: "Mapa del sitio web",
            subtitle: "Acceso directo a todas las secciones principales de la aplicación.",
        },
        accesibilitat: {
            title: "Declaración de Accesibilidad",
            intro: {
                title: "Introducción",
                p1Part1: "El Govern de les Illes Balears se ha comprometido a hacer accesible su sitio web y su aplicación para dispositivos móviles, de conformidad con",
                p1LinkText: "el Real Decreto 1112/2018",
                p1Part2: ", de 7 de septiembre, de accesibilidad de los sitios web y aplicaciones móviles del sector público.",
                p2Part1: "La presente declaración de accesibilidad se aplica al sitio web",
                p2Part2: "y excluye las páginas que conducen a enlaces externos.",
            },
            compliment: {
                title: "Situación de cumplimiento",
                introPart1: "Este sitio web es parcialmente conforme con",
                introLinkText: "el RD 1112/2018",
                introPart2: "a causa de las excepciones y de la falta de conformidad de los aspectos que se indican a continuación.",
            },
            // Los apartados se muestran todos, en orden (item1, item2...): para añadir o quitar alguno solo
            // hay que tocar esta lista, en catalán y en castellano.
            noAccesible: {
                title: "Lista de contenido no accesible y explicación del motivo",
                item1: {
                    title: "Lista no ordenada mal construida (WCAG 1.3.1 Información y relaciones)",
                    desc1: "En las pantallas que pertenecen a un grupo del menú lateral (Consulta, Configuración, Monitorizar y Acción masiva), el submenú desplegado se muestra dentro de un elemento contenedor (DIV) que es hijo directo de la lista (UL) del menú, en lugar de estar dentro de un elemento de lista (LI). Los lectores de pantalla pueden anunciar de manera incorrecta la estructura y el número de elementos de esta lista.",
                    desc2: "Motivo: el menú lateral lo genera un componente de una biblioteca común a varias aplicaciones del Govern de les Illes Balears, que no se puede modificar de manera independiente en esta aplicación. Las entradas del menú ya se han corregido y está previsto corregir el submenú en una próxima versión de la biblioteca.",
                },
                item2: {
                    title: "Campos de formulario sin etiqueta y cambios de idioma sin identificar en las propiedades de configuración (WCAG 1.3.1 Información y relaciones, 3.3.2 Etiquetas o instrucciones y 3.1.2 Idioma de las partes)",
                    desc1: "En las pantallas de propiedades de configuración (general y de la entidad), la descripción de cada propiedad es visible junto al campo pero no está asociada programáticamente a él, y algunos textos en otro idioma no están identificados. Los lectores de pantalla pueden no anunciar el nombre del campo cuando recibe el foco.",
                    desc2: "Motivo: son pantallas de uso exclusivo del superadministrador. Está previsto corregirlo antes de la próxima revisión.",
                },
            },
            preparacio: {
                title: "Preparación de la presente declaración",
                elaborat: "Esta declaración se ha elaborado mediante autoevaluación realizada por el equipo de desarrollo utilizando la herramienta automatizada: Rastreador Web del Observatorio de Accesibilidad Web.",
                darreraRevisio: "Última revisión: 18/11/2026",
                properaRevisio: "Próxima revisión programada: 18/11/2027",
                norma: "Norma de referencia: UNE-EN 301549:2022, niveles A y AA",
                mostra: "Muestra evaluada: 43 páginas de la aplicación, con los roles de usuario, administrador de entidad y superadministrador",
                resultatTitle: "Resultado",
                puntuacioLabel: "Puntuación media del sitio web",
                puntuacioVal: "9,60",
                nivellLabel: "Nivel de adecuación estimado",
                nivellVal: "AA",
                situacioLabel: "Situación de cumplimiento estimada",
                situacioVal: "Parcialmente conforme",
                responsive: "El sitio web está diseñado para su visualización responsive, de manera que se visualiza de forma óptima en dispositivos tableta y móviles.",
            },
            contacte: {
                title: "Observaciones y datos de contacto",
                p1: "El Govern de les Illes Balears pretende continuar mejorando y ofrecer a los ciudadanos el mejor servicio posible. Podéis realizar comunicaciones sobre requisitos de accesibilidad (artículo 10.2.a) del RD 1112/2018, como por ejemplo:",
                li1: "Informar sobre cualquier posible incumplimiento por parte de este sitio web",
                li2: "Transmitir otras dificultades de acceso al contenido",
                li3: "Formular cualquier otra consulta o sugerencia de mejora relativa a la accesibilidad del sitio web",
                p2Part1: "A través del siguiente formulario de",
                p2LinkText: "contacto",
                p2Part2: "o llamando al teléfono 971177140. Puede presentar:",
                li4: "Una queja relativa al cumplimiento de los requisitos del RD 1112/2018, o",
                li5: "Una solicitud de información accesible relativa a:",
                li5a: "Contenidos que están excluidos del ámbito de aplicación del RD 1112/2018 según lo establecido en el artículo 3, apartado 4, o",
                li5b: "Contenidos que están exentos del cumplimiento de los requisitos de accesibilidad por imponer una carga desproporcionada.",
                p4Part1: "A través del siguiente procedimiento:",
                p4LinkText: "Peticiones de información accesible y quejas relativas a la accesibilidad de sitios web y aplicaciones móviles.",
            },
            procediment: {
                title: "Procedimiento de aplicación",
                p1: "El procedimiento de reclamación recogido en el artículo 13 del RD 1112/2018 entró en vigor el 20 de septiembre de 2020.",
                p2: "Si una vez realizada una solicitud de información accesible o una queja, esta ha sido desestimada, no se está de acuerdo con la decisión adoptada, o la respuesta no cumple los requisitos contemplados en el artículo 12.5, la persona interesada podrá iniciar una reclamación. Igualmente, se podrá iniciar una reclamación en el caso de que haya transcurrido el plazo de veinte días hábiles sin haber obtenido respuesta.",
                p3Part1: "La reclamación puede ser presentada a través del procedimiento",
                p3LinkText: "Reclamaciones relativas a la accesibilidad de sitios web y aplicaciones móviles",
            },
            opcional: {
                title: "Contenido opcional",
                mesures: "Medidas de accesibilidad adicionales implementadas: estructura de encabezados revisada (un único encabezado principal H1 por pantalla, sin saltos de nivel y sin subtítulos marcados como encabezados), entradas del menú lateral marcadas como elementos de lista, etiquetas de los desplegables de los filtros y de los formularios asociadas correctamente al campo, textos largos de los avisos y de las tablas marcados como párrafos, y enlaces al mapa del sitio y a la declaración de accesibilidad en todas las pantallas.",
                config: "Configuración técnica recomendada: navegadores actualizados (Chrome, Firefox, Edge, Safari en sus dos últimas versiones), resolución mínima de 1280x720 píxeles, y soporte de zoom hasta 200% sin pérdida de contenido o funcionalidad.",
                recursos: "Recursos de interés: Guía de accesibilidad web del W3C (https://www.w3.org/WAI/), validadores automáticos de accesibilidad (https://achecker.ca/), y documentación oficial del Real Decreto 1112/2018.",
            },
        },
        notFound: "No encontrado",
        forbidden: "No tiene el rol o permiso adecuado para acceder a este recurso.",
        senseEntitat: "No tiene ninguna entidad asignada. Contacte con el administrador.",
    }
};

export default translationEs;
