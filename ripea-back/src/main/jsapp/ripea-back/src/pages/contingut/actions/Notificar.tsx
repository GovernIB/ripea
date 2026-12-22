import { useEffect, useState } from 'react';
import { Grid, Alert, Box, Tooltip, Icon, Typography } from '@mui/material';
import { useMuiFormDialogApiRef, useBaseAppContext, useFormContext, useResourceApiService } from 'reactlib';
import { useTranslation } from 'react-i18next';
import FormActionDialog from '../../../components/FormActionDialog.tsx';
import GridFormField, { GridButton } from '../../../components/GridFormField.tsx';
import TabComponent from '../../../components/TabComponent.tsx';
import useCreate, { useCreateRepresentant } from '../../interessats/actions/Create.tsx';
import * as builder from '../../../util/springFilterUtils.ts';
import { InteressatDetail } from '../../interessats/details/InteressatDetail.tsx';
import Load from '../../../components/Load.tsx';
import { useSession } from '@src/components/SessionStorageContext.tsx';
import useNumRemeses from '@src/hooks/useNumRemeses.ts';

const perspectives = ['REPRESENTANT', 'ADRESSA'];
const AdditionalInfo = (props: any) => {
    const { data, onEdit, onEditRepresentant } = props;
    const { t } = useTranslation();

    const { isReady: apiIsReady, find: apiFindAll } = useResourceApiService('interessatResource');
    const [interessats, setInteressats] = useState<any[]>([]);

    useEffect(() => {
        if (apiIsReady) {
            if (data?.interessats?.length > 0) {
                const filter = builder.inside(
                    'id',
                    data?.interessats?.map?.((interessat: any) => interessat?.id)
                );
                apiFindAll({ unpaged: true, filter, perspectives }).then((app) => {
                    setInteressats(app?.rows);
                });
            } else {
                setInteressats([]);
            }
        }
    }, [apiIsReady, data?.interessats]);

    const tabs: any[] = interessats.map((interessat: any, index: number) => {
        const destinatari = interessat?.representantInfo ?? interessat;

        const adressaPendent = !!data?.entregaPostal && destinatari?.campsAdressaPendents?.length > 0;

        return {
            value: interessat?.id,
            label: (
                <Box component="span" sx={{ display: 'flex', alignItems: 'center', gap: 0.5 }}>
                    {t('page.document.action.notificar.enviament')} {index + 1}
                    {adressaPendent && (
                        <Icon fontSize="small" color="warning">
                            warning_amber
                        </Icon>
                    )}
                </Box>
            ),
            content: (
                <InteressatDetail
                    entity={interessat}
                    isShowDireccio={!!data?.entregaPostal}
                    showCampsPendents={!!data?.entregaPostal}
                    onEdit={() => onEdit(interessat)}
                    onEditRepresentant={() => onEditRepresentant(interessat)}
                />
            ),
        };
    });

    return <TabComponent tabs={tabs} variant="scrollable" />;
};

const NotificarForm = () => {
    const { t } = useTranslation();
    const { data, apiRef: formApiRef } = useFormContext();
    const { create, update, content } = useCreate();
    const { value: numInteressats, save: setNumInteressats } = useSession(`expedient-${data?.expedient?.id}-numInteressats`);
    const extension = data?.nom?.split('.').pop();

    const onCreateInteressat = (result?: any) => {
        formApiRef?.current?.setFieldValue('interessats', [
            ...(data?.interessats ?? []),
            {
                id: result?.id,
                description: result?.codiNom,
            },
        ]);
        setNumInteressats(numInteressats + 1);
    };

    // Després d'editar un interessat (o el seu representant) es torna a assignar la llista amb un array nou:
    // així es recarreguen les taules i el servidor recalcula els avisos sense perdre la resta del formulari.
    const onUpdateInteressat = (result?: any) => {
        formApiRef?.current?.setFieldValue(
            'interessats',
            (data?.interessats ?? []).map((interessat: any) =>
                interessat?.id === result?.id ? { id: result?.id, description: result?.codiNom } : interessat
            )
        );
    };
    // El callback del representant no rep l'interessat desat: la llista de titulars no canvia
    const { update: updateRepresentant, content: contentRepresentant } = useCreateRepresentant(() => onUpdateInteressat());

    const grupsFilter: string = builder.and(builder.eq('expedient.id', data?.expedient?.id));

    const interessatsFilter: string = builder.and(builder.eq('expedient.id', data?.expedient?.id), builder.eq('esRepresentant', false));

    // entregaPostalCie: true/false segons NOTIB; null si no s'ha pogut verificar (el check queda habilitat)
    const entregaPostalCieInactiu = data?.entregaPostalCie === false;
    const entregaPostalTooltip = entregaPostalCieInactiu
        ? t('page.document.action.notificar.entregaPostal.cieInactiu')
        : data?.entregaPostalCie == null
          ? t('page.document.action.notificar.entregaPostal.cieNoVerificat')
          : '';

    return (
        <Grid container direction={'row'} columnSpacing={1} rowSpacing={1}>
            {data?.interessatsAmbAvis?.length > 0 && (
                <Alert severity={'warning'}>
                    {t('page.document.action.notificar.alert.interessatsAmbAvis.title')}
                    <br />
                    <br />
                    <ul>
                        <li>
                            <b>{t('page.document.action.notificar.alert.interessatsAmbAvis.marcat.title')}</b>{' '}
                            {t('page.document.action.notificar.alert.interessatsAmbAvis.marcat.description')}
                        </li>
                        <li>
                            <b>{t('page.document.action.notificar.alert.interessatsAmbAvis.noMarcat.title')}</b>{' '}
                            {t('page.document.action.notificar.alert.interessatsAmbAvis.noMarcat.description')}{' '}
                            <u>{t('page.document.action.notificar.alert.interessatsAmbAvis.noMarcat.warning')}</u>
                        </li>
                    </ul>

                    <br />
                    {t('page.document.action.notificar.alert.interessatsAmbAvis.description')}
                    <br />
                    <ul>
                        {data?.interessatsAmbAvis?.map?.((i: any, index: any) => (
                            <li key={i?.id}>
                                {t('page.document.action.notificar.enviament')} {index + 1} - {t('page.document.action.notificar.titular')}{' '}
                                : {i?.description}{' '}
                            </li>
                        ))}
                    </ul>
                </Alert>
            )}
            {data?.administracioSir && (
                <Alert severity={'warning'}>
                    {t('page.document.action.notificar.alert.administracioSir.title')}
                    <b>{t('page.document.action.notificar.alert.administracioSir.warning')}</b>
                </Alert>
            )}
            {data?.administracioSirFormat && (
                <Alert severity={'info'} sx={{ mb: 1 }}>
                    <Typography>{t('page.document.action.notificar.alert.format.document', { extension })}</Typography>
                    <Typography>{t('page.document.action.notificar.alert.format.noSir')}</Typography>
                    <Typography>{t('page.document.action.notificar.alert.format.sir')}</Typography>
                </Alert>
            )}

            <GridFormField name="tipus" required hiddenEnumValues={['MANUAL']} />
            <GridFormField name="estat" required disabled />

            <GridFormField name="grups" multiple filter={grupsFilter} />
            <GridFormField size={'grow'} name="interessats" multiple filter={interessatsFilter} />

            <GridButton
                size={'auto'}
                icon={'person_add'}
                title={t('page.interessat.action.new.label')}
                sx={{ minWidth: 0, px: 1.75 }}
                onClick={() => {
                    create({ expedient: data?.expedient }, onCreateInteressat);
                }}
            />
            {content}
            {contentRepresentant}

            <GridFormField name="concepte" required />
            <GridFormField name="serveiTipus" required />
            <GridFormField name="descripcio" type={'textarea'} />
            <GridFormField name="dataProgramada" type={'date'} componentProps={{ title: t('page.contingut.detalle.dataProgramada') }} />
            <GridFormField size={6} name="duracio" componentProps={{ title: t('page.contingut.detalle.duracio') }} />
            <GridFormField
                size={6}
                name="dataCaducitat"
                type={'date'}
                componentProps={{ title: t('page.contingut.detalle.dataCaducitat') }}
            />
            <GridFormField name="retard" componentProps={{ title: t('page.contingut.detalle.retard') }} />
            {/* El Tooltip va sobre un Box perquè GridFormField no reenvia ref ni events al seu Grid */}
            <Tooltip title={entregaPostalTooltip} describeChild placement="bottom-start">
                <Box sx={{ width: '100%' }} hidden={!data?.permetreEnviamentPostal}>
                    <GridFormField name="entregaPostal" disabled={entregaPostalCieInactiu} />
                </Box>
            </Tooltip>

            <Grid size={12}>
                {/* Gatear per longitud: un array buit [] és truthy i faria renderitzar
                AdditionalInfo amb 0 pestanyes, deixant el Load intern de TabComponent
                (sense noEffect) girant indefinidament quan no hi ha destinataris. */}
                <Load value={data?.interessats?.length} noEffect>
                    <AdditionalInfo
                        data={data}
                        onEdit={(interessat: any) =>
                            update(
                                interessat?.id,
                                onUpdateInteressat,
                                // Amb representant, l'adreça postal que compta és la seva
                                data?.entregaPostal && !interessat?.representantInfo ? interessat?.campsAdressaPendents : undefined
                            )
                        }
                        onEditRepresentant={(interessat: any) =>
                            updateRepresentant(
                                interessat?.id,
                                interessat,
                                data?.entregaPostal ? interessat?.representantInfo?.campsAdressaPendents : undefined
                            )
                        }
                    />
                </Load>
            </Grid>
        </Grid>
    );
};

const Notificar = (props: any) => {
    const { t } = useTranslation();

    return (
        <FormActionDialog
            resourceName={'documentResource'}
            action={'NOTIFICAR'}
            title={t('page.document.action.notificar.title')}
            formDialogButtons={[
                { icon: 'mail', text: t('page.document.action.notificar.button'), componentProps: { variant: 'contained' }, value: true },
                { text: t('common.cancel'), componentProps: { variant: 'outlined' }, value: false },
            ]}
            {...props}
            initialOnChange
        >
            <NotificarForm />
        </FormActionDialog>
    );
};

const useNotificar = (entity?: any, refresh?: () => void) => {
    const { t } = useTranslation();
    const apiRef = useMuiFormDialogApiRef();
    const { temporalMessageShow } = useBaseAppContext();
    const { recomptar: recomptarRemeses } = useNumRemeses(entity?.id);

    const handleShow = (id: any, row: any): void => {
        apiRef.current?.show?.(id, {
            nom: row?.nom,
            expedient: row?.expedient,
        });
    };
    // Sense recarregar la pàgina: es refresca la graella de contingut (estat i icona de notificació del
    // document) i el comptador de la pestanya "Remeses" (la pestanya mateixa llegeix les remeses en obrir-la).
    const onSuccess = (): void => {
        refresh?.();
        recomptarRemeses();
        temporalMessageShow(null, t('page.document.action.notificar.ok'), 'success');
    };

    return {
        handleShow,
        content: <Notificar apiRef={apiRef} onSuccess={onSuccess} />,
    };
};
export default useNotificar;
