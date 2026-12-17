import {useTranslation} from 'react-i18next';
import {useLocation, useNavigate, useParams, Link as RrLink} from 'react-router-dom';
import {GridPage, useBaseAppContext, useResourceApiService} from 'reactlib';
import React, {useState, useEffect, useRef} from "react";
import {Typography, Grid, Icon, IconButton, Link, Alert, Button, Box, alpha, Paper, Divider, Tooltip, Badge, useTheme} from '@mui/material';
import {formatDate} from '../../../util/dateUtils.ts';
import TabComponent from "../../../components/TabComponent.tsx";
import InteressatsGrid from "../../interessats/InteressatsGrid.tsx";
import DocumentsGrid from "../../contingut/DocumentsGrid.tsx";
import Carpeta from "../../carpeta/details/Carpeta.tsx";
import ContingutBreadcrumb from "./ContingutBreadcrumb.tsx";
import TasquesExpedientGrid from "../../tasca/TasquesExpedientGrid.tsx";
import AnotacionsExpedientGrid from "../../anotacioExpedient/AnotacionsExpedientGrid.tsx";
import ExpedientActionButton from "./ExpedientActionButton.tsx";
import MetaDadaGrid from "../../dada/MetaDadaGrid.tsx";
import {COLOR_PRIORITAT, StyledEstat, StyledPrioritat} from "../ExpedientGrid.tsx";
import {ExpedientComment} from "../../CommentDialog.tsx";
import RemesaGrid from "../../remesa/RemesaGrid.tsx";
import PublicacioGrid from "../../publicacio/PublicacioGrid.tsx";
import {DetailCard} from "../../../components/CardData.tsx";
import {ScreenFrame} from "../../../components/ScreenFrame.tsx";
import Load from "../../../components/Load.tsx";
import {useUserSession} from "../../../components/Session.tsx";
import {useActions} from "./CommonActions.tsx";
import useAlerta from "./Alerta.tsx";
import useErrorValidacio, { getResumErrorsText } from "./ErrorValidacio.tsx";
import SseExpedient, {useProcesSegonPlaSession, useValidacioSession} from "../../../components/SseExpedient.tsx";
import {type ProcesSegonPla, ProcesSegonPlaAlert, useProcesSegonPlaDialog} from "../../../components/ProcesSegonPla.tsx";
import {setTitlePageText} from "../../../TitleHeaderConfigurator.tsx";
import {FieldData, MuiDetail} from "../../../components/MuiDetail.tsx";
import {ErrorPage} from "../../../components/ErrorPage.tsx";
import * as builder from "../../../util/springFilterUtils.ts";
import { accentColor } from "../../../theme";
import { getReadableTextColor } from '@src/components/StyledLabel.tsx';
import { icons } from '@src/util/icons';
import {useSession} from "@src/components/SessionStorageContext.tsx";
import useNumRemeses from "@src/hooks/useNumRemeses.ts";

const border= { border: '1px solid #e3e3e3', borderRadius: '4px' };

const ExpedientsRelacionats = (props:any) => {
    const { entity: expedient, relacionats, eliminarRelacio } = props;
    const { t } = useTranslation();

    return <Load value={relacionats.length > 0} noEffect>
        <Grid size={12} my={1}>
        <DetailCard title={t('page.contingut.action.importarExpedient.title')} display={'flex'} flexDirection={'column'} sx={{ px: 1 }} hidden={relacionats?.length==0}>
            {
                relacionats?.map((relacionat:any) =>
                    <Grid key={relacionat?.id} container display={'flex'} alignItems="center">
                        <Grid size={1}>
                            <Icon sx={{ fontSize: "1.3rem", paddingTop: "4px" }}>drive_file_move</Icon>
                        </Grid>
                        <Grid size={10}>
                            <Link sx={{ fontSize: "0.9rem", color: accentColor }} href={`./${relacionat?.id}`}>{relacionat?.nom}</Link>
                        </Grid>
                        <Grid size={1}>
                            {expedient?.potRelacionar &&
                                <IconButton
                                    onClick={()=>eliminarRelacio(expedient?.id, expedient, relacionat?.id)}
                                    title={t('page.expedient.action.eliminarRelacio.label')}
                                    sx={{ color: 'text.primary' }}>
                                    <Icon sx={{ fontSize: "1.3rem" }}>link_off</Icon>
                                </IconButton>
                            }
                        </Grid>
                    </Grid>
                )
            }
        </DetailCard>
    </Grid>
    </Load>
}

const ExpedientInfoContret = (props:any) => {
    const { onExpand, entity: expedient, fields, relacionats, readOnly, onProcesSegonPlaClose } = props;
    const { t } = useTranslation();

    const iconButtonStyle = {
        border: '1px solid',
        borderColor: 'divider',
        bgcolor: 'background.paper',
    };
    const iconStyle = { mr: 0, fontSize: '22px' };

    // Estat
    const labelEstat =
        expedient?.estatAdditionalInfo?.nom ?? fields.find((field: any) => field.name === 'estat')?.options?.[expedient?.estat];
    const colorEstat = expedient?.estatAdditionalInfo
        ? expedient?.estatAdditionalInfo?.color
        : expedient?.estat === 'TANCAT'
          ? '#9e9e9e'
          : undefined;
    const iconColorEstat = getReadableTextColor(colorEstat);

    // Prioritat
    const colorPrioritat = COLOR_PRIORITAT[expedient?.prioritat];
    const iconColorPrioritat = getReadableTextColor(colorPrioritat);
    const labelPrioritat = fields.find((field: any) => field.name === 'prioritat')?.options?.[expedient?.prioritat];

    return (
        <Paper
            elevation={2}
            sx={{
                display: 'flex',
                flexDirection: 'column',
                borderRadius: 2,
                alignItems: 'center',
                gap: 2,
                py: 2,
                px: 4,
            }}
        >
            <IconButton size="small" onClick={onExpand} sx={{ border: '1px solid', borderColor: 'divider' }}>
                <Icon sx={{ mr: 0 }}>chevron_right</Icon>
            </IconButton>
            <Divider sx={{ width: '30px' }} />
            <Tooltip title={t('page.expedient.detall.procedimentServei') + expedient?.metaExpedient?.description} arrow placement="right">
                <IconButton sx={{ cursor: 'default', ...iconButtonStyle }}>
                    <Icon sx={{ ...iconStyle }}>assignment</Icon>
                </IconButton>
            </Tooltip>
            <Tooltip title={t('page.expedient.detall.estat') + labelEstat} arrow placement="right">
                <IconButton sx={{ cursor: 'default',...iconButtonStyle, backgroundColor: colorEstat, '&:hover': { bgcolor: colorEstat}}}>
                    <Icon sx={{ color: iconColorEstat,...iconStyle }}>folder</Icon>
                </IconButton>
            </Tooltip>
            <Tooltip title={t('page.expedient.detall.prioritat') + labelPrioritat} arrow placement="right">
                <IconButton sx={{ cursor: 'default', ...iconButtonStyle, backgroundColor: colorPrioritat, '&:hover': { bgcolor: colorPrioritat } }}>
                    <Icon sx={{ color: iconColorPrioritat, ...iconStyle }}>flag</Icon>
                </IconButton>
            </Tooltip>

            {relacionats.length > 0 &&
                <Tooltip
                    title={`${t('page.contingut.action.importarExpedient.title')}: ${relacionats.map((relacionat: any) => relacionat.nom).join(', ')}`}
                    arrow
                    placement="right"
                >
                    <Badge badgeContent={relacionats?.length} color="error">
                        <IconButton sx={{ cursor: 'default', ...iconButtonStyle }}>
                            <Icon sx={{ ...iconStyle }}>account_tree</Icon>
                        </IconButton>
                    </Badge>
                </Tooltip>}
            <Divider sx={{ width: '30px' }} />
            {!readOnly && (
                <ExpedientActionButton entity={expedient} variant="icon" iconStyle={iconStyle} iconButtonStyle={iconButtonStyle} onProcesSegonPlaClose={onProcesSegonPlaClose} />
            )}
        </Paper>
    );
};

const ExpedientInfoExpandit = (props:any) => {
    const {title, entity: expedient, fields, xs, readOnly, onCollapse, relacionats, eliminarRelacio, hideNom, onProcesSegonPlaClose} = props;
    const { t } = useTranslation();

    const buttonExpand = (
        <IconButton
            size="small"
            onClick={onCollapse}
            sx={{
                border: '1px solid',
                borderColor: 'divider',
                boxShadow: 1,
                bgcolor: 'background.paper',
            }}
        >
            <Icon sx={{mr:0}}>chevron_left</Icon>
        </IconButton>
    );

    return (
        <MuiDetail entity={expedient} fields={fields}>
            <DetailCard title={title ?? t('page.expedient.detall.title')} size={xs} actionHeader={buttonExpand}>
                <FieldData size={8} field={'numero'} />
                <FieldData size={4} field={'ntiClasificacionSia'} sx={{ borderRight: '1px solid' }} />
                {!hideNom && <FieldData field={'nom'} />}
                <FieldData field={'metaExpedient'} />
                <FieldData field={'organGestor'} />
                <FieldData field={'ntiFechaApertura'}>{formatDate(expedient?.ntiFechaApertura)}</FieldData>
                <FieldData
                    size={8}
                    field={'estat'}
                    renderCell={(formattedValue: string) => <StyledEstat entity={expedient}>{formattedValue}</StyledEstat>}
                />
                <FieldData
                    size={4}
                    sx={{ borderRight: '1px solid' }}
                    field={'prioritat'}
                    renderCell={(formattedValue: string) => <StyledPrioritat entity={expedient}>{formattedValue}</StyledPrioritat>}
                />

                {expedient?.grup && <FieldData field={'grup'} sx={{ borderBottom: '1px solid', borderBottomColor: 'divider' }} />}

                <ExpedientsRelacionats entity={expedient} relacionats={relacionats} eliminarRelacio={eliminarRelacio} />

                {!readOnly && (
                    <Grid size={12} display={'flex'} justifyContent={'end'} p={1}>
                        <ExpedientActionButton entity={expedient} onProcesSegonPlaClose={onProcesSegonPlaClose} />
                    </Grid>
                )}
            </DetailCard>
        </MuiDetail>
    );
}

export const ExpedientInfo = (props: any) => {
    // hideNom: la pantalla ja mostra el nom de l'expedient com a títol (ScreenFrame)
    // onProcesSegonPlaClose: actualització de la fitxa en tancar el diàleg de progrés del tancament (veure useTancar)
    const { expanded, entity: expedient, fields, setExpanded, hideNom, onProcesSegonPlaClose } = props;
    const {
        isReady: apiIsReady,
        find: apiFind,
    } = useResourceApiService('expedientResource');
    const {temporalMessageShow} = useBaseAppContext();
    const [relacionats, setRelacionats] = useState<any[]>([]);

    const findRelacionats = () => {
        apiFind({
            filter: builder.or(
                builder.exists(builder.eq('relacionatsPer.id', expedient?.id)),
                builder.exists(builder.eq('relacionatsAmb.id', expedient?.id)),
            ),
            unpaged: true,
        })
            .then((result) => {
                setRelacionats(result?.rows)
            })
            .catch((error) => {
                temporalMessageShow(null, error?.message, 'error');
                setRelacionats([])
            });
    }

    const {eliminarRelacio} = useActions(findRelacionats)

    useEffect(() => {
        if (apiIsReady) {
            findRelacionats()
        }
    }, [apiIsReady, expedient]);


    return expanded ? (
        <ExpedientInfoExpandit entity={expedient} fields={fields} onCollapse={() => setExpanded(false)} hideNom={hideNom} relacionats={relacionats} eliminarRelacio={eliminarRelacio} onProcesSegonPlaClose={onProcesSegonPlaClose}/>
    ) : (
        <ExpedientInfoContret entity={expedient} fields={fields} onExpand={() => setExpanded(true)} relacionats={relacionats} onProcesSegonPlaClose={onProcesSegonPlaClose}/>
    );
};

const ExpedientAlert = (props:any) => {
    const {entity: expedient, onProcesSegonPlaClose} = props;
    const { t } = useTranslation();
    const {value: user, rol} = useUserSession();
    const {value: validacio} = useValidacioSession()

    const refresh = () => {
        window.location.reload();
    }

    const {agafar} = useActions(refresh);
    const {handleOpen: handelAlert, dialog: dialogAlert, count} = useAlerta();
    const {handleOpen: hanldeErrorValidacio, dialog: dialogErrorValidacio} = useErrorValidacio();
    // En tancar el diàleg, la fitxa s'actualitza sense recarregar la pàgina (veure Expedient.actualitzarPerProcesSegonPla)
    const {show: showProgres, dialog: dialogProgres} = useProcesSegonPlaDialog(onProcesSegonPlaClose);

    return (
        <Box sx={{ display: 'flex', flexDirection: 'column', gap: 1}}>
            <ProcesSegonPlaAlert proces={expedient?.procesSegonPla} onShowProgress={showProgres}/>
            {expedient?.agafatPer?.id != user?.codi &&
                expedient?.usuariActualWrite &&
                !rol?.isAdminLectura &&
                user?.rolActual != 'IPA_ADMIN' && (
                    <Alert
                        severity="info"
                        action={
                            <Button sx={{ py: 0 }} onClick={() => agafar(expedient?.id, expedient)} variant="outlined">
                                <Icon>lock</Icon>
                                <Typography variant={'subtitle2'} component="span">
                                    {t('page.expedient.action.agafar.label')}
                                </Typography>
                            </Button>
                        }
                    >
                        {t('page.expedient.alert.owner')}
                    </Alert>
                )}
            {expedient?.estat == 'OBERT' && expedient?.hasEsborranys && user?.sessionScope?.isConvertirDefinitiuActiu && (
                <Alert severity="info">{t('page.expedient.alert.esborranys')}</Alert>
            )}
            {expedient?.estat == 'OBERT' && expedient?.pendentExecucioMassiva && (
                <Alert severity="warning">{t('page.expedient.alert.moureTot.info')}</Alert>
            )}
            {expedient?.numAlert != 0 && (count === null || count !== 0) && (
                <Alert
                    severity="warning"
                    action={
                        <Button sx={{ py: 0 }} variant="outlined" onClick={() => handelAlert(expedient?.id, expedient)}>
                            <Icon>search</Icon>
                            <Typography variant={'subtitle2'} component="span">
                                {t('common.consult')}
                            </Typography>
                        </Button>
                    }
                >
                    {t('page.expedient.alert.alert')}
                </Alert>
            )}
            {((!expedient?.valid && validacio?.errorsValidacio == null) || validacio?.errorsValidacio?.length > 0) &&
                (() => {
                    const llistaErrors = validacio?.errorsValidacio?.length > 0 ? validacio.errorsValidacio : expedient?.errors || [];

                    const textAlerta = llistaErrors.length > 0 ? getResumErrorsText(llistaErrors, t) : t('page.expedient.alert.validation');

                    return (
                        <Alert
                            severity="warning"
                            action={
                                <Button sx={{ py: 0 }} variant="outlined" onClick={() => hanldeErrorValidacio(expedient?.id, expedient)}>
                                    <Icon>search</Icon>
                                    <Typography variant={'subtitle2'} component="span">
                                        {t('common.consult')}
                                    </Typography>
                                </Button>
                            }
                        >
                            {textAlerta}
                        </Alert>
                    );
                })()}
            {dialogAlert}
            {dialogErrorValidacio}
            {dialogProgres}
        </Box>
    );
}

const HeaderMain = (props: any) => {
    const { expedient, fields, isCarpetaUrl, carpetaNode, expanded } = props;
    const theme = useTheme();
    const headerTextColor = theme.palette.text.primary;

    const campsExpedientContret = [
        { name: 'numero', value: expedient?.numero },
        { name: 'ntiClasificacionSia', value: expedient?.ntiClasificacionSia },
        { name: 'organGestor', value: expedient?.organGestor?.description },
        { name: 'ntiFechaApertura', value: formatDate(expedient?.ntiFechaApertura) },
        { name: 'grup', value: expedient?.grup?.description },
    ];

    return (
        <>
            {isCarpetaUrl && expedient?.id != null && (
                <Box sx={{ display: 'flex', flexWrap: 'wrap', alignItems: 'center', columnGap: 0.5, rowGap: 0.5 }}>
                    <Link component={RrLink} to={`/contingut/${expedient.id}`} underline="hover" color="inherit" variant="body2">
                        {expedient.nom}
                    </Link>
                    <Icon sx={{ fontSize: '1.1rem', color: 'text.secondary', flexShrink: 0 }} aria-hidden>
                        chevron_right
                    </Icon>
                    <ContingutBreadcrumb expedient={expedient} carpetaNode={carpetaNode} />
                </Box>
            )}
            {!expanded && (
                <Box sx={{ display: 'flex', flexWrap: 'wrap', alignItems: 'center', gap: 2 }}>
                    {campsExpedientContret.map((camp, index) => (
                        <React.Fragment key={camp.name}>
                            {index > 0 && <Divider orientation="vertical" flexItem sx={{ borderColor: headerTextColor, opacity: 0.5 }} />}
                            <Typography variant="body2" sx={{ fontWeight: 'bold', color: headerTextColor }}>
                                {fields.find((field: any) => field?.name === camp.name)?.label}:&nbsp;
                                <Typography component="span" variant="body2">
                                    {camp.value ?? '-'}
                                </Typography>
                            </Typography>
                        </React.Fragment>
                    ))}
                </Box>
            )}
        </>
    );
};

// Qui té agafat l'expedient: va a la dreta de la barra de títol del ScreenFrame
const AgafatPer = (props: any) => {
    const { expedient, alliberar, user } = props;
    const { t } = useTranslation();
    if (!expedient?.agafatPer) return null;
    return (
        <Typography
            variant={'subtitle1'}
            component="p"
            sx={{
                border,
                flexShrink: 0,
                whiteSpace: 'nowrap',
                bgcolor: (theme) => alpha(theme.palette.common.white, 0.9),
                color: (theme) => theme.palette.getContrastText(theme.palette.common.white),
            }}
            px={2}
        >
            {t('page.expedient.title')} {t('page.expedient.detall.agafatPer')}: {expedient?.agafatPer?.description}
            {expedient?.agafatPer?.id == user?.codi && (
                <IconButton
                    aria-label="lock_open"
                    color={'inherit'}
                    onClick={() => alliberar(expedient?.id, expedient)}
                    title={t('page.expedient.action.lliberar.label')}
                >
                    <Icon>lock_open</Icon>
                </IconButton>
            )}
        </Typography>
    );
};

const CARPETA_PATH_PERSPECTIVES = ['PATH', 'RESTRICCIONS', 'RESPONSABLE_RESTRICCIO'];

const perspectives = ['BASIC', 'AVISOS', 'COUNT', 'ESTAT', 'AMB_PINBAL', "META_EXPEDIENT", "PERMIS_CONTINGUT", "AUDITORIA"];
const Expedient = () => {
    const location = useLocation();
    const { t } = useTranslation();
    const { id } = useParams();
    const navigate = useNavigate();
    const [error, setError] = useState<any>();

    const refresh = () => {
        window.location.reload();
    };

    const { value: user, save: apiSave } = useUserSession();
    const { alliberar } = useActions(refresh);

    const { isReady: apiIsReady, getOne: appGetOne, currentFields: fields } = useResourceApiService('expedientResource');
    const { isReady: apiCarpetaReady, getOne: carpetaGetOne } = useResourceApiService('carpetaResource');

    const [expedient, setExpedient] = useState<any>();
    const [carpetaNode, setCarpetaNode] = useState<any>();
    // Darrera petició de l'expedient per un procés en segon pla: si n'arriben dues seguides (inici i fi, o l'event SSE i
    // el tancament del diàleg), només s'aplica la resposta de la darrera.
    const peticioProcesSegonPla = useRef<number>(0);
    // Refresc del contingut (pestanya de documents) quan acaba un procés en segon pla, i operacioId de l'últim pel qual
    // ja s'ha fet (l'event SSE de fi i el tancament del diàleg de progrés el demanarien dues vegades).
    const [versioContingut, setVersioContingut] = useState<number>(0);
    const procesContingutRefrescat = useRef<string | null>(null);

    useEffect(() => {
        if (!apiIsReady || id == null) {
            return;
        }
        let cancelled = false;
        // Descarta les peticions de l'expedient anterior que encara no han arribat
        peticioProcesSegonPla.current++;
        setError(undefined);

        const load = async () => {
            try {
                const app = await appGetOne(id, { perspectives });
                if (cancelled) {
                    return;
                }
                setCarpetaNode(null);
                setExpedient(app);
                return;
            } catch {
                /* id no és d'un expedient */
            }

            if (user.sessionScope?.isContingutCarpetaDetallAccesActiva !== true) {
                if (!cancelled) {
                    navigate('/expedient', { replace: true });
                }
                return;
            }

            if (!apiCarpetaReady) {
                return;
            }

            try {
                const carpeta = await carpetaGetOne(id, { perspectives: CARPETA_PATH_PERSPECTIVES });
                if (cancelled) {
                    return;
                }
                const expedientId = carpeta?.expedient?.id;
                if (expedientId == null) {
                    if (!cancelled) {
                        navigate('/expedient', { replace: true });
                    }
                    return;
                }
                const app = await appGetOne(expedientId, { perspectives });
                if (cancelled) {
                    return;
                }
                setCarpetaNode(carpeta);
                setExpedient(app);
            } catch {
                if (!cancelled) {
                    navigate('/expedient', { replace: true });
                }
            }
        };

        void load();
        return () => {
            cancelled = true;
        };
    }, [apiIsReady, apiCarpetaReady, id, navigate, user, user?.sessionScope?.isContingutCarpetaDetallAccesActiva]);

    // Quan canvia la validació de l'expedient (event SSE, que s'envia un cop confirmada la transacció) es torna a
    // demanar l'expedient. potTancar, tancarDisabledMessage, valid, metaDocumentsFaltants... es calculen al servidor
    // a partir de la validació: sense tornar-los a demanar, l'avís es refrescava però el menú d'accions mantenia els
    // valors de la càrrega inicial (p.ex. "Tanca..." deshabilitat després d'informar la dada obligatòria que faltava).
    // No es fa servir onChange de useValidacioSession: és d'un sol consumidor i l'avís (component fill) el marca com a
    // processat abans que s'executi aquest efecte. Cada event arriba com a objecte nou, i per això basta la dependència.
    const { value: validacio } = useValidacioSession();
    useEffect(() => {
        const expedientId = expedient?.id;
        if (validacio == null || expedientId == null || validacio?.expedientId != expedientId) {
            return;
        }
        let cancelled = false;
        appGetOne(expedientId, { perspectives })
            .then((app) => {
                if (!cancelled) {
                    setExpedient(app);
                }
            })
            .catch(() => {
                /* Es manté l'expedient carregat: l'avís de validació ja mostra la validació nova */
            });
        return () => {
            cancelled = true;
        };
    }, [validacio]);

    /**
     * Actualitza la fitxa, sense recarregar la pàgina, quan comença o acaba un procés en segon pla sobre l'expedient
     * (p.ex. el tancament):
     *  - es torna a demanar l'expedient: el bloqueig (procesSegonPla, potModificar...) i l'estat es calculen al servidor;
     *  - si el procés ja ha acabat, es refresca també el contingut (el tancament firma documents, els passa a definitius,
     *    esborra els esborranys...).
     * S'hi arriba per l'event SSE (també quan el procés el fa un altre usuari) i en tancar el diàleg de progrés, per si
     * s'ha perdut l'event. proces pot ser undefined si el diàleg es tanca abans de la primera consulta.
     */
    const actualitzarPerProcesSegonPla = (proces?: ProcesSegonPla | null) => {
        const expedientId = expedient?.id;
        if (expedientId == null || (proces != null && proces.elementId != expedientId)) {
            return;
        }
        const peticio = ++peticioProcesSegonPla.current;
        appGetOne(expedientId, { perspectives })
            .then((app) => {
                if (peticio === peticioProcesSegonPla.current) {
                    setExpedient(app);
                }
            })
            .catch(() => {
                /* Es manté l'expedient carregat */
            });
        if (proces?.operacioId && proces.estat !== 'EN_CURS' && procesContingutRefrescat.current !== proces.operacioId) {
            procesContingutRefrescat.current = proces.operacioId;
            setVersioContingut((versio) => versio + 1);
        }
    };
    const { value: procesSegonPla } = useProcesSegonPlaSession();
    useEffect(() => {
        if (procesSegonPla != null) {
            actualitzarPerProcesSegonPla(procesSegonPla);
        }
    }, [procesSegonPla]);

    useEffect(() => {
        if (expedient) {
            const title = carpetaNode?.nom ? `${expedient?.nom} — ${carpetaNode.nom}` : expedient?.nom;
            setTitlePageText(title);
        }
    }, [expedient, carpetaNode]);

    useEffect(() => {
        if (user?.conf?.informacioExpedientExpandit !== undefined) {
            setExpanded(user.conf.informacioExpedientExpandit);
        }
    }, [user?.conf?.informacioExpedientExpandit]);

    const [numContingut, setNumContingut] = useState<number>(expedient?.numContingut);
    // const [numInteressats, setNumInteressats] = useState<number>(expedient?.numInteressats);
    const [numTasques, setNumTasques] = useState<number>(expedient?.numTasques);
    const [numDades, setNumDades] = useState<number>(expedient?.numDades);
    const [numAnotacions, setNumAnotacions] = useState<number>(expedient?.numAnotacions);
    const [numPublicacions, setNumPublicacions] = useState<number>(expedient?.numPublicacions);
    const [expanded, setExpanded] = useState<boolean>(!!user?.conf?.informacioExpedientExpandit);

    // Comptadors compartits per sessió: les accions que creen interessats o remeses des d'altres pantalles
    // (diàlegs de notificar, PINBAL...) els actualitzen sense recarregar la pàgina. La clau va amb l'id de
    // l'expedient, i no amb el de la URL, perquè dins una carpeta la URL porta l'id de la carpeta.
    const {value: numInteressats, save: setNumInteressats, remove: removeNumInteressats} = useSession(`expedient-${expedient?.id}-numInteressats`)
    useEffect(() => {
        setNumInteressats(expedient?.numInteressats)
        return () => {
            removeNumInteressats()
        }
    }, [expedient]);

    const {value: numRemeses, save: setNumRemeses, remove: removeNumRemeses} = useNumRemeses(expedient?.id)
    useEffect(() => {
        if (expedient?.id == null) {
            return;
        }
        setNumRemeses(expedient?.numRemeses)
        return () => {
            removeNumRemeses()
        }
    }, [expedient]);

    const handleToggle = () => {
        const nouValor = !expanded;
        setExpanded(nouValor);

        apiSave({ canviInformacioExpandit: nouValor });
    };

    if (error) return <ErrorPage error={error} />;

    const isCarpetaUrl = carpetaNode != null;

    const tabs = [
        {
            value: 'contingut',
            label: t('page.contingut.tabs.contingut'),
            content:
                isCarpetaUrl && id != null ? (
                    <Carpeta key={`carpeta-${id}`} expedient={expedient} carpetaId={id} onRowCountChange={setNumContingut} refreshKey={versioContingut} />
                ) : (
                    <DocumentsGrid key={`expedient-${expedient?.id}`} entity={expedient} onRowCountChange={setNumContingut} refreshKey={versioContingut} />
                ),
            badge: numContingut ?? expedient?.numContingut,
            showZero: true,
        },
        {
            value: 'dades',
            label: t('page.contingut.tabs.dades'),
            content: <MetaDadaGrid entity={expedient} onRowCountChange={setNumDades} />,
            badge: numDades ?? expedient?.numDades,
            hidden: !expedient?.numMetaDades,
            showZero: true,
        },
        {
            value: 'interessats',
            label: t('page.contingut.tabs.interessats'),
            content: (
                <InteressatsGrid
                    entity={expedient}
                    num={numInteressats ?? expedient?.numInteressats}
                    onRowCountChange={setNumInteressats}
                />
            ),
            badge: numInteressats ?? expedient?.numInteressats,
            showZero: true,
        },
        {
            value: 'remeses',
            label: t('page.contingut.tabs.remeses'),
            content: <RemesaGrid entity={expedient} onRowCountChange={setNumRemeses} />,
            badge: numRemeses ?? expedient?.numRemeses,
            // Apareix en crear-se la primera remesa; si ja hi era, no s'amaga encara que s'esborrin totes
            hidden: !expedient?.numRemeses && !numRemeses,
            showZero: true,
        },
        {
            value: 'publicacions',
            label: t('page.contingut.tabs.publicacions'),
            content: <PublicacioGrid entity={expedient} onRowCountChange={setNumPublicacions} />,
            badge: numPublicacions ?? expedient?.numPublicacions,
            hidden: !expedient?.numPublicacions,
            showZero: true,
        },
        {
            value: 'anotacions',
            label: t('page.contingut.tabs.anotacions'),
            content: <AnotacionsExpedientGrid id={expedient?.id} onRowCountChange={setNumAnotacions} />,
            badge: numAnotacions ?? expedient?.numAnotacions,
            hidden: !expedient?.numAnotacions,
            showZero: true,
        },
        {
            value: 'tasques',
            label: t('page.contingut.tabs.tasques'),
            content: <TasquesExpedientGrid entity={expedient} onRowCountChange={setNumTasques} />,
            badge: numTasques ?? expedient?.numTasques,
            hidden: expedient?.hideTasca,
            showZero: true,
        },
    ];

    return (
        <GridPage>
            {expedient?.id != null && <SseExpedient id={expedient.id} />}
            <ScreenFrame
                icon={icons.expedient}
                title={expedient?.nom ?? ''}
                actions={<AgafatPer expedient={expedient} alliberar={alliberar} user={user} />}
            >
            <Load value={expedient} noEffect>
                <>
                    <HeaderMain
                        expedient={expedient}
                        isCarpetaUrl={isCarpetaUrl}
                        carpetaNode={carpetaNode}
                        fields={fields}
                        expanded={expanded}
                    />
                    <Box sx={{ display: 'flex', gap: 2, alignItems: 'flex-start' }}>
                        <Box sx={{ width: expanded ? 444 : 72, flexShrink: 0 }}>
                            <ExpedientInfo entity={expedient} fields={fields} expanded={expanded} setExpanded={handleToggle} hideNom onProcesSegonPlaClose={actualitzarPerProcesSegonPla} />
                        </Box>
                        <Box sx={{ flex: 1, minWidth: 0 }}>
                            <ExpedientAlert entity={expedient} onProcesSegonPlaClose={actualitzarPerProcesSegonPla} />
                            <Box>
                                <TabComponent
                                    tabs={tabs}
                                    defaultValue={location.state?.tab}
                                    variant="scrollable"
                                    headerAdditionalData={expedient?.potModificar ? <ExpedientComment entity={expedient} /> : <></>}
                                />
                            </Box>
                        </Box>
                    </Box>
                </>
            </Load>
            </ScreenFrame>
        </GridPage>
    );
}

export default Expedient;
