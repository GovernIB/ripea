import { useState } from 'react';
import { Alert, Grid, Icon, IconButton } from '@mui/material';
import { MuiDialog, useBaseAppContext, useResourceApiService } from 'reactlib';
import { useTranslation } from 'react-i18next';
import { DetailCard, DetailCardContent } from '../../../components/CardData.tsx';
import Load from '../../../components/Load.tsx';
import { useCloseDialogButtons } from '@src/util/buttonsOverride.tsx';

export const InteressatDetail = (props: any) => {
    const { entity, isShowDireccio = true, showCampsPendents, onEdit, onEditRepresentant } = props;
    const { t } = useTranslation();
    const representant = entity?.representantInfo;
    const destinatari = representant ?? entity;

    const direccion = [
        destinatari?.codiPostal,
        destinatari?.municipiNom,
        destinatari?.provinciaNom,
        destinatari?.paisNom,
        // !representant ?entity?.adresa :representant?.adresa,
    ]
        .flat() // aplana posibles arrays
        .filter(Boolean) // elimina undefined, null, '' o false
        .join(', '); // une con coma y espacio

    const getTipusVia = (tipusVia: string) => {
        return tipusVia ? t(`enum.tipusVia.${tipusVia}`) : '';
    };

    const editButton = (onClick?: () => void) =>
        onClick && (
            <IconButton size="small" title={t('common.update')} onClick={onClick}>
                <Icon fontSize="small">edit</Icon>
            </IconButton>
        );

    const campsPendents: string[] = showCampsPendents ? (destinatari?.campsAdressaPendents ?? []) : [];
    const avisCampsPendents = campsPendents.length > 0 && (
        <Grid size={12}>
            <Alert severity="warning">
                {t('page.document.action.notificar.dadesPendents', {
                    camps: campsPendents.map((camp) => t(`page.document.action.notificar.camps.${camp}`)).join(', '),
                })}
            </Alert>
        </Grid>
    );

    return (
        <Grid container direction={'row'} columnSpacing={1} rowSpacing={1}>
            {entity?.incapacitat == true && (!entity?.representant || entity?.representant?.incapacitat) && (
                <Alert severity="warning">{t('page.interessat.alert.incapacitat')}</Alert>
            )}

            <DetailCard title={t('page.interessat.title')} actionHeader={editButton(onEdit)}>
                <DetailCardContent title={t('page.interessat.detall.nif')} size={4}>
                    {entity?.documentNum}
                </DetailCardContent>
                <DetailCardContent title={`${t('page.interessat.detall.nom')} / ${t('page.interessat.detall.raoSocial')}`} size={4}>
                    {entity?.nomComplet} {entity?.raoSocial}
                </DetailCardContent>
                <DetailCardContent title={t('page.interessat.detall.llinatges')} size={4}>
                    {entity?.llinatge1} {entity?.llinatge2}
                </DetailCardContent>
                <DetailCardContent title={t('page.interessat.detall.email')} size={4}>
                    {entity?.email}
                </DetailCardContent>
                <DetailCardContent title={t('page.interessat.detall.telefon')} size={4}>
                    {entity?.telefon}
                </DetailCardContent>
                <DetailCardContent title={t('page.interessat.detall.incapacitat')} size={4}>
                    {entity?.incapacitat}
                </DetailCardContent>
                <DetailCardContent
                    hidden={!!representant || !isShowDireccio}
                    title={
                        <>
                            <Icon sx={{ mr: 1 }}>place</Icon>
                            {t('page.interessat.detall.direccioPostal')}
                        </>
                    }
                    size={6}
                >
                    {(entity?.adressaTipus == 'NACIONAL' || entity?.adressaTipus == 'ESTRANGER') && (
                        <>
                            {getTipusVia(entity?.adressaTipusVia)} {entity?.adresa} {entity?.adressaNumCasa}
                        </>
                    )}
                    {entity?.adressaTipus == 'APARTAT_CORREUS' && (
                        <>
                            {getTipusVia(entity?.adressaTipusVia)} {entity?.adresa} {entity?.adressaNumCasa} {entity?.adresaApartatCorreus}
                        </>
                    )}
                    {entity?.adressaTipus == 'SENSE_NORMALITZAR' && <>{entity?.adresa}</>}
                </DetailCardContent>
                <DetailCardContent hidden={!!representant || !isShowDireccio} size={6}>
                    {direccion}
                </DetailCardContent>
                {!representant && avisCampsPendents}
            </DetailCard>

            <DetailCard title={t('page.interessat.rep')} hidden={!representant} actionHeader={editButton(onEditRepresentant)}>
                <DetailCardContent title={t('page.interessat.detall.nif')} size={4}>
                    {representant?.documentNum}
                </DetailCardContent>
                <DetailCardContent title={`${t('page.interessat.detall.nom')} / ${t('page.interessat.detall.raoSocial')}`} size={4}>
                    {representant?.nom} {representant?.raoSocial}
                </DetailCardContent>
                <DetailCardContent title={t('page.interessat.detall.llinatges')} size={4}>
                    {representant?.llinatge1} {representant?.llinatge2}
                </DetailCardContent>
                <DetailCardContent title={t('page.interessat.detall.email')} size={4}>
                    {representant?.email}
                </DetailCardContent>
                <DetailCardContent title={t('page.interessat.detall.telefon')} size={4}>
                    {representant?.telefon}
                </DetailCardContent>
                <DetailCardContent title={t('page.interessat.detall.incapacitat')} size={4}>
                    {representant?.incapacitat}
                </DetailCardContent>
                <DetailCardContent
                    hidden={!isShowDireccio}
                    title={
                        <>
                            <Icon sx={{ mr: 1 }}>place</Icon>
                            {t('page.interessat.detall.direccioPostal')}
                        </>
                    }
                    size={6}
                >
                    {(representant?.adressaTipus == 'NACIONAL' || representant?.adressaTipus == 'ESTRANGER') && (
                        <>
                            {getTipusVia(representant?.adressaTipusVia)} {representant?.adresa} {representant?.adressaNumCasa}
                        </>
                    )}
                    {representant?.adressaTipus == 'APARTAT_CORREUS' && (
                        <>
                            {getTipusVia(representant?.adressaTipusVia)} {representant?.adresa} {representant?.adressaNumCasa}{' '}
                            {representant?.adresaApartatCorreus}
                        </>
                    )}
                    {representant?.adressaTipus == 'SENSE_NORMALITZAR' && <>{representant?.adresa}</>}
                </DetailCardContent>
                <DetailCardContent hidden={!isShowDireccio} size={6}>
                    {direccion}
                </DetailCardContent>
                {avisCampsPendents}
            </DetailCard>
        </Grid>
    );
};

const perspectives = ['REPRESENTANT', 'ADRESSA'];
const useInteressatDetail = () => {
    const { t } = useTranslation();

    const [open, setOpen] = useState(false);
    const [entity, setEntity] = useState<any>();

    const { isReady: apiIsReady, getOne: apiGetOne } = useResourceApiService('interessatResource');
    const { temporalMessageShow } = useBaseAppContext();

    const handleOpen = (id: any) => {
        if (apiIsReady && id) {
            apiGetOne(id, { perspectives })
                .then((app) => setEntity(app))
                .catch((error) => {
                    handleClose();
                    temporalMessageShow(null, error?.message, 'error');
                });
        }
        setOpen(true);
    };

    const handleClose = (reason?: string) => {
        if (reason !== 'backdropClick') {
            setEntity(undefined);
            setOpen(false);
        }
    };

    const closeButtons = useCloseDialogButtons('close');
    const dialog = (
        <MuiDialog
            open={open}
            closeCallback={handleClose}
            title={t('page.interessat.action.detail.title')}
            componentProps={{ fullWidth: true, maxWidth: 'md' }}
            buttons={closeButtons}
            buttonCallback={(value: any): void => {
                if (value == 'close') {
                    handleClose();
                }
            }}
        >
            <Load value={entity}>
                <InteressatDetail entity={entity} />
            </Load>
        </MuiDialog>
    );

    return {
        handleOpen,
        handleClose,
        dialog,
    };
};
export default useInteressatDetail;
