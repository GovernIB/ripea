import { MuiFormDialog, useMuiFormDialogApiRef, useBaseAppContext } from 'reactlib';
import { useTranslation } from 'react-i18next';
import { InteressatsGridForm } from '../InteressatsGridForm.tsx';
import { useRef } from 'react';

const CreateForm = ({ campsPendentsRef, ...props }: any) => {
    return (
        <MuiFormDialog resourceName={'interessatResource'} onClose={(reason?: string) => reason !== 'backdropClick'} {...props}>
            <InteressatsGridForm campsPendentsRef={campsPendentsRef} />
        </MuiFormDialog>
    );
};
const useCreate = (refresh?: () => void) => {
    const { t } = useTranslation();
    // Ref (no estat): el diàleg conserva el contingut de quan es va crear, així que una prop no hi arribaria
    const campsPendentsRef = useRef<string[]>(undefined);
    const apiRef = useMuiFormDialogApiRef();
    const { temporalMessageShow } = useBaseAppContext();

    const create = (additionalData?: any, after?: (result?: any) => void) => {
        campsPendentsRef.current = undefined;
        apiRef.current
            ?.show(undefined, additionalData)
            .then((result: any) => {
                after?.(result);
                refresh?.();
                temporalMessageShow(null, t('page.interessat.action.new.ok', { data: result }), 'success');
            })
            .catch((error: any) => {
                error?.message && temporalMessageShow(null, error?.message, 'error');
            });
    };

    const update = (id: any, after?: (result?: any) => void, campsPendents?: string[]) => {
        campsPendentsRef.current = campsPendents;
        apiRef.current
            ?.show(id)
            .then((result: any) => {
                after?.(result);
                refresh?.();
                temporalMessageShow(null, t('page.interessat.action.update.ok', { data: result }), 'success');
            })
            .catch((error: any) => {
                error?.message && temporalMessageShow(null, error?.message, 'error');
            });
    };

    return {
        create,
        update,
        content: <CreateForm resourceTitle={t('page.interessat.title')} apiRef={apiRef} campsPendentsRef={campsPendentsRef} />,
    };
};
export const useCreateRepresentant = (refresh?: () => void) => {
    const { t } = useTranslation();
    // Ref (no estat): el diàleg conserva el contingut de quan es va crear, així que una prop no hi arribaria
    const campsPendentsRef = useRef<string[]>(undefined);
    const apiRef = useMuiFormDialogApiRef();
    const { temporalMessageShow } = useBaseAppContext();

    const create = (id: any, row: any) => {
        campsPendentsRef.current = undefined;
        apiRef.current
            ?.show(undefined, {
                expedient: row?.expedient,
                representat: { id: id },
                esRepresentant: true,
            })
            .then((data: any) => {
                refresh?.();
                temporalMessageShow(null, t('page.interessat.action.createRep.ok', { data }), 'success');
            })
            .catch((error) => {
                if (error?.message) temporalMessageShow(null, error?.message, 'error');
            });
    };
    const update = (_id: any, row: any, campsPendents?: string[]) => {
        campsPendentsRef.current = campsPendents;
        apiRef.current
            ?.show(row?.representant?.id, { representat: { id: row?.id } })
            .then((data: any) => {
                refresh?.();
                temporalMessageShow(null, t('page.interessat.action.updateRep.ok', { data }), 'success');
            })
            .catch((error) => {
                if (error?.message) temporalMessageShow(null, error?.message, 'error');
            });
    };

    return {
        create,
        update,
        content: <CreateForm resourceTitle={t('page.interessat.rep')} apiRef={apiRef} campsPendentsRef={campsPendentsRef} />,
    };
};
export default useCreate;
