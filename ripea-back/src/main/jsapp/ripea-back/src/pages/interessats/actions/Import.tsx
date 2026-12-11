import {useEffect, useMemo, useState} from "react";
import {Grid, Icon} from "@mui/material";
import {DataGridPro} from "@mui/x-data-grid-pro";
import {useMuiFormDialogApiRef, useBaseAppContext, useFormContext} from "reactlib";
import {useTranslation} from "react-i18next";
import FormActionDialog from "../../../components/FormActionDialog.tsx";
import GridFormField, {FileFormField} from "../../../components/GridFormField.tsx";
import Load from "../../../components/Load.tsx";
import {InteressatCell, RepresentantCell} from '@src/components/PersonaCell.tsx';

const ImportForm = () => {
    const {t} = useTranslation();
    const {data, apiRef} = useFormContext();
    const [selectedRows, setSelectedRows] = useState<any[]>([]);

    const columns = useMemo(() => [
        {
            field: 'tipus',
            headerName: t('page.interessat.grid.title'),
            flex: 0.75,
        },
        {
            field: 'documentNum',
            headerName: '',
            flex: 0.5,
            renderCell: (params:any) => <>
                {params?.row?.documentNum}
                {params?.row?.jaExistentExpedient &&
                    <Icon color={"warning"} title={t('page.interessat.alert.jaExistentExpedient')}>warning</Icon>}
                {Object.entries(params?.row?.errors)?.map(([key, value]) => (
                    <Icon key={key} title={`${key}: ${value}`} color={'error'}>error</Icon>
                ))}
            </>
        },
        {
            field: 'nomComplet',// organNom
            headerName: '',
            flex: 0.75,
            valueFormatter: (value: any, row:any) => row?.organNom ?? value,
            renderCell: (params:any) => <InteressatCell interessat={{...params?.row, nomComplet: params?.formattedValue}} senseDocument/>,
        },
        {
            field: 'representant',
            headerName: t('page.interessat.grid.representant'),
            flex: 0.75,
            renderCell: (params:any) => <RepresentantCell reference={params?.row?.representant}/>,
        },
    ], [t]);

    useEffect(() => {
        apiRef?.current?.setFieldValue("interessatsPerImportar", data?.interessatsFitxer?.filter((i:any)=>selectedRows.includes(i.id)))
    }, [selectedRows]);

    return <Grid container direction={"row"} columnSpacing={1} rowSpacing={1}>
		<GridFormField name="tipusImportacio" required/>
        <FileFormField name="fitxerJsonInteressats" required/>

        <Load value={data?.interessatsFitxer} noEffect>
            <Grid size={12}>
            <DataGridPro
                rows={data?.interessatsFitxer}
                columns={columns}
                onRowSelectionModelChange={(newSelection) => {
                    setSelectedRows([...newSelection.ids]);
                }}
                isRowSelectable={(params: any) => Object.keys(params?.row?.errors)?.length == 0}

                style={{
                    maxHeight: 162 + 52 * 4,
                }}
                checkboxSelection
                disableRowSelectionOnClick
                disableColumnMenu
                disableColumnSorting
            />
            </Grid>
        </Load>
    </Grid>
}

const Import = (props:any) => {
    const {t} = useTranslation();

    return <FormActionDialog
        resourceName={"interessatResource"}
        action={"IMPORTAR"}
        title={t('page.interessat.action.importar.title')}
        formDialogComponentProps={{fullWidth: true, maxWidth: 'md'}}
        formDialogButtons={[
            {icon: 'download', text: t('common.import'), componentProps: { variant: 'contained' }, value: true },
            {text: t('common.cancel'), componentProps: { variant: 'outlined' }, value: false },
        ]}
        {...props}
    >
        <ImportForm/>
    </FormActionDialog>
}
const useImport = (entity:any, refresh?: () => void) => {
    const {t} = useTranslation();
    const apiRef = useMuiFormDialogApiRef();
    const {temporalMessageShow} = useBaseAppContext();

    const handleShow = (): void => {
        apiRef.current?.show?.(undefined, {
            expedient: {id: entity?.id},
        })
    }
    const onSuccess = (): void => {
        refresh?.()
        temporalMessageShow(null, t('page.interessat.action.importar.ok'), 'success');
    }

    return {
        handleShow,
        content: <Import apiRef={apiRef} onSuccess={onSuccess}/>
    }
}
export default useImport;