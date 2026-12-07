import {Grid} from "@mui/material";
import {
    useFormContext,
    useMuiDataGridApiRef,
} from 'reactlib';
import {useTranslation} from "react-i18next";
import GridFormField from "../../components/GridFormField.tsx";
import * as builder from "../../util/springFilterUtils.ts";
import { formatDate } from "../../util/dateUtils.ts";
import useTascaActions from "./details/TascaActions.tsx";
import {StyledPrioritat} from "../expedient/ExpedientGrid.tsx";
import {TascaComment} from "../CommentDialog.tsx";
import StyledMuiGrid, {ToolbarButton} from '../../components/StyledMuiGrid.tsx';
import useTascaDetail from "./details/TascaDetail.tsx";
import {StyledDate, TascaView, TascaViewSelector, useTascaView} from "./TasquesGrid.tsx";
import {useState} from "react";
import {TascaCalendar} from "@src/pages/tasca/TascaCalendar.tsx";
import {TascaKanban} from "@src/pages/tasca/TascaKanban.tsx";
import useCreate from "@src/pages/tasca/actions/Create.tsx";
import {UsuariCell} from '@src/components/PersonaCell.tsx';

export const TasquesGridForm = () => {
    const { data } = useFormContext();

    const metaTascaFilter: string = builder.and(
        builder.eq("metaExpedient.id", data?.metaExpedient?.id),
        builder.eq("activa", true),
    );

    return <Grid container direction={"row"} columnSpacing={1} rowSpacing={1}>
        <GridFormField name="metaExpedientTasca" filter={metaTascaFilter}/>
        <GridFormField name="metaExpedientTascaDescription" type={"textarea"} readOnly disabled/>
        <GridFormField name="responsables" multiple required/>
        <GridFormField name="observadors" multiple/>
        <GridFormField size={6} name="duracio" debounce/>
        <GridFormField size={6} name="dataLimit" type={"date"}/>
        <GridFormField name="titol"/>
        <GridFormField name="observacions" type={"textarea"}/>
        <GridFormField name="prioritat" required/>
    </Grid>
}

const perspectives = ["RESPONSABLES_RESUM", "CONTEXT_USUARI", "AUDITORIA"]
const columns = [
    {
        field: 'metaExpedientTasca',
        flex: 0.5,
    },
    {
        field: 'dataInici',
        flex: 0.55,
        valueFormatter: (value: any) => formatDate(value)
    },
    {
        field: 'dataLimit',
        flex: 0.45,
        valueFormatter: (value: any) => formatDate(value, "DD/MM/Y"),
        renderCell: (params: any) => <StyledDate entity={params?.row}>{params?.formattedValue}</StyledDate>
    },
    {
        field: 'titol',
        flex: 0.5,
    },
    {
        field: 'observacions',
        flex: 0.5,
    },
    {
        field: 'responsablesStr',
        renderCell: (params: any) => <UsuariCell value={params?.row?.responsables} />,
        flex: 0.5,
        sortable: false,
    },
    {
        field: 'responsableActual',
        renderCell: (params: any) => <UsuariCell value={params?.row?.responsableActual} />,
        flex: 0.5,
        sortable: false,
    },
    {
        field: 'estat',
        flex: 0.5,
    },
    {
        field: 'prioritat',
        flex: 0.5,
        renderCell: (params: any) => <StyledPrioritat entity={params?.row}>{params.formattedValue}</StyledPrioritat>
    },
];

const sortModel:any = [{field: 'id', sort: 'asc'}];
const TasquesExpedientGrid = (props: any) => {
    const { entity, onRowCountChange } = props;
    const { t } = useTranslation();
    const apiRef = useMuiDataGridApiRef();

    const additionalColumns = [
        ...columns,
        {
            field: 'numComentaris',
            headerName: '',
            sortable: false,
            flex: 0.25,
            renderCell: (params: any) => <TascaComment
                entity={params?.row}
                readOnly={params?.row?.usuariActualOnlyObservador}
                onClose={apiRef?.current?.refresh}
            />
        },
    ]

    const refresh = () => {
        apiRef?.current?.refresh?.();
        setReload((v) => v + 1)
    }

    const { actions, components } = useTascaActions(entity, refresh);
    const { handleOpen, dialog } = useTascaDetail();

    const filter = builder.eq('expedient.id', entity?.id)
    const createAdditionalData = {
        expedient: {id: entity?.id},
        metaExpedient: entity?.metaExpedient,
    };

    const { vista, setVista } = useTascaView('expedientTascaView');
    const viewSelector = <TascaViewSelector value={vista} onChange={setVista}/>

    const [reload, setReload] = useState(0);
    const { handleShow: handleCreate, content: createContent } = useCreate(refresh);
    const createButton = entity?.potModificar
        ? <ToolbarButton
            title={t('common.create')}
            icon={'add'}
            color={'primary'}
            onClick={() => handleCreate(createAdditionalData)}
        >{t('page.tasca.action.new.label')}</ToolbarButton>
        : null;

    return <>
        {vista != TascaView.table && <>
            <Grid container display={'flex'} justifyContent={'end'} alignItems={'center'} columnGap={1} mb={1}>
                {viewSelector}
                {createButton}
            </Grid>
            {vista == TascaView.kanban && <TascaKanban actions={actions} filter={filter} perspectives={perspectives} reloadTrigger={reload} onEventClick={(tasca: any) => handleOpen(tasca?.id)} />}
            {vista == TascaView.calendar && <TascaCalendar actions={actions} filter={filter} perspectives={perspectives} reloadTrigger={reload} onEventClick={(tasca: any) => handleOpen(tasca?.id)} />}
            {createContent}
        </>}

        {vista == TascaView.table &&
            <StyledMuiGrid
                apiRef={apiRef}
                resourceName="expedientTascaResource"
                persistentStateKey={"expedientTascaResource_expedientTab"}
                popupEditFormDialogResourceTitle={t('page.tasca.title')}
                columns={additionalColumns}
                paginationActive={false}
                autoHeight
                filter={filter}
                perspectives={perspectives}
                sortModel={sortModel}
                onRowCountChange={onRowCountChange}
                popupEditCreateActive
                toolbarCreateTitle={t('page.tasca.action.new.label')}
                toolbarShowQuickFilter
                popupEditFormContent={<TasquesGridForm/>}
                popupEditFormComponentProps={{perspectives: ["RESPONSABLES_RESUM"]}}
                formAdditionalData={createAdditionalData}
                rowAdditionalActions={actions}
                toolbarElementsWithPositions={[
                    {
                        position: 1,
                        element: viewSelector,
                    }
                ]}
                toolbarShowCreate={entity?.potModificar}

                onRowClick={(params: any) => handleOpen(params?.row?.id)}
                popupEditFormI18nKeys={{
                    createSuccess: 'page.tasca.action.new.ok',
                }}
            />}
        {components}
        {dialog}
    </>
}

export default TasquesExpedientGrid;
