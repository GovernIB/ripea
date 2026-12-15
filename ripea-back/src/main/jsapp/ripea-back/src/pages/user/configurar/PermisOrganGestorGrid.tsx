import {useTranslation} from "react-i18next";
import {
    MuiDialog,
    useMuiDataGridApiRef,
} from "reactlib";
import StyledMuiGrid, {ToolbarButton} from "../../../components/StyledMuiGrid.tsx";
import {Icon} from "@mui/material";
import {useState} from "react";
import {
    usePermisActions,
    usePermisOrganGestorCreate,
    usePermisOrganGestorModify
} from "../actions/ModifyPermis.tsx";
import Load from "../../../components/Load.tsx";
import {PermisSidCell} from '@src/components/PersonaCell.tsx';

const sortModel: any = [{field: 'sid', sort: 'asc'}]
const columns = [
    {
        field: 'principal',
        flex: 1,
    },
    {
        field: 'sid',
        flex: 1,
        renderCell: (params:any) => <PermisSidCell {...params?.row} />,
    },
    {
        field: 'create',
        flex: 0.5,
        sortable: false,
        renderCell: (params:any) => (params?.row?.create && <Icon>check</Icon>),
    },
    {
        field: 'read',
        flex: 0.5,
        sortable: false,
        renderCell: (params:any) => (params?.row?.user && <Icon>check</Icon>),
    },
    {
        field: 'write',
        flex: 0.5,
        sortable: false,
        renderCell: (params:any) => (params?.row?.write && <Icon>check</Icon>),
    },
    {
        field: 'delete',
        flex: 0.5,
        sortable: false,
        renderCell: (params:any) => (params?.row?.delete && <Icon>check</Icon>),
    },
    {
        field: 'procedimentsComuns',
        flex: 0.5,
        sortable: false,
        renderCell: (params:any) => (params?.row?.procedimentsComuns && <Icon>check</Icon>),
    },
    {
        field: 'admin',
        flex: 0.5,
        sortable: false,
        renderCell: (params:any) => (params?.row?.admin && <Icon>check</Icon>),
    },
    {
        field: 'adminComuns',
        flex: 0.5,
        sortable: false,
        renderCell: (params:any) => (params?.row?.adminComuns && <Icon>check</Icon>),
    },
    {
        field: 'disseny',
        flex: 0.5,
        sortable: false,
        renderCell: (params:any) => (params?.row?.disseny && <Icon>check</Icon>),
    },
]

// Contingut de la graella de permisos d'un òrgan gestor, reutilitzable tant en una pàgina
// pròpia (ruta /organgestor/:id/permis) com dins d'una finestra modal.
export const PermisOrganGestorContent = ({id}: {id: string}) => {
    const {t} = useTranslation();
    const gridApiRef = useMuiDataGridApiRef();

    const refresh = () => {
        gridApiRef?.current?.refresh?.();
    }

    const { eliminar } = usePermisActions(refresh)
    const { handleShow: handelCreate, content: contentCreate } = usePermisOrganGestorCreate(refresh);
    const { handleShow: handelModify, content: contentModify } = usePermisOrganGestorModify(refresh);
    const actions = [
        {
            label: t('common.update'),
            icon: "edit",
            showInMenu: true,
            onClick: (_rowId:any, row:any) => handelModify(id, row),
        },
        {
            label: t('common.delete'),
            icon: "delete",
            showInMenu: true,
            onClick: (permisId:any) => eliminar(permisId, {
                classType: 'ORGAN',
                objectId: id,
            }),
        },
    ]

    return <Load value={id}>
        <StyledMuiGrid
            apiRef={gridApiRef}
            resourceName={"aclSidResource"}
            persistentStateActive={false}
            popupEditUpdateActive
            columns={columns}
            sortModel={sortModel}
            namedQueries={[`ORGAN#${id}`]}
            perspectives={[`PERMISION#ORGAN#${id}`]}
            rowAdditionalActions={actions}
            toolbarElementsWithPositions={[
                {
                    position: 3,
                    element: <ToolbarButton title={t('common.create')} icon={'add'} onClick={()=>handelCreate(id)} color={'primary'}>
                        {t('common.nouPermis')}
                    </ToolbarButton>,
                },
            ]}
            toolbarHideCreate
        />
        {contentCreate}
        {contentModify}
    </Load>
}

// Finestra modal amb els permisos d'un òrgan gestor, per obrir-la sense sortir de la pantalla
// de llistat (evita perdre la pàgina/vista/scroll en tornar).
export const useOrganGestorPermisDialog = (refresh?: () => void) => {
    const {t} = useTranslation();
    const [open, setOpen] = useState<any>();
    const [entity, setEntity] = useState<any>();

    const handleShow = (entity:any) => {
        setEntity(entity);
        setOpen(true);
    }
    const handleClose = () => {
        setEntity(undefined);
        setOpen(false);
        refresh?.();
    }

    const dialog =
        <MuiDialog
            open={open}
            closeCallback={handleClose}
            title={t('page.user.menu.organPermis', {nom: entity?.nom})}
            componentProps={{ fullWidth: true, maxWidth: 'xl' }}
        >
            <PermisOrganGestorContent id={entity?.id}/>
        </MuiDialog>

    return {
        handleShow,
        handleClose,
        dialog,
    }
}
