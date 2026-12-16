import {useTranslation} from "react-i18next";
import {
    GridPage,
    MuiDialog,
    useMuiDataGridApiRef,
} from "reactlib";
import StyledMuiGrid, {ToolbarButton} from "../../../components/StyledMuiGrid.tsx";
import {Icon} from "@mui/material";
import {usePermisEntitatCreate, usePermisEntitatModify, usePermisActions} from "../actions/ModifyPermis.tsx";
import {useEntitatSession} from "../../../components/Session.tsx";
import {useMemo, useState} from "react";
import {PermisSidCell} from '@src/components/PersonaCell.tsx';
import Load from "@src/components/Load.tsx";
import {icons} from "@src/util/icons.ts";
import ScreenFrame from "@src/components/ScreenFrame.tsx";

const sortModel: any = [{field: 'sic', sort: 'asc'}]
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
        field: 'admin',
        flex: 0.5,
        sortable: false,
        renderCell: (params:any) => (params?.row?.admin && <Icon>check</Icon>),
    },
    {
        field: 'adminLectura',
        flex: 0.5,
        sortable: false,
        renderCell: (params:any) => (params?.row?.adminLectura && <Icon>check</Icon>),
    },
    {
        field: 'user',
        flex: 0.5,
        sortable: false,
        renderCell: (params:any) => (params?.row?.user && <Icon>check</Icon>),
    },
]

const PermisEntitatGrid = ({ id }:any) => {
    const {t} = useTranslation();
    const {value: entitat} = useEntitatSession()
    const gridApiRef = useMuiDataGridApiRef();

    const entitatId = useMemo(() => (
        id || entitat?.id
    ), [id, entitat?.id])

    const refresh = () => {
        gridApiRef?.current?.refresh?.();
    }

    const { eliminar } = usePermisActions(refresh)
    const { handleShow: handelCreate, content: contentCreate } = usePermisEntitatCreate(refresh);
    const { handleShow: handelModify, content: contentModify } = usePermisEntitatModify(refresh);
    const actions = [
        {
            label: t('common.update'),
            icon: "edit",
            showInMenu: true,
            onClick: (_id:any, row:any) => handelModify(entitatId, row),
        },
        {
            label: t('common.delete'),
            icon: "delete",
            showInMenu: true,
            onClick: (id:any) => eliminar(id, {
                classType: 'ENTITY',
                objectId: entitatId,
            }),
        },
    ]

    return <>
        <StyledMuiGrid
            apiRef={gridApiRef}
            resourceName={"aclSidResource"}
            persistentStateActive={false}
            popupEditUpdateActive
            columns={columns}
            sortModel={sortModel}
            namedQueries={[`ENTITY#${entitatId}`]}
            perspectives={[`PERMISION#ENTITY#${entitatId}`]}
            rowAdditionalActions={actions}
            toolbarElementsWithPositions={[
                {
                    position: 3,
                    element: <ToolbarButton
                        title={t('page.permision.action.new.label')}
                        icon={'add'}
                        onClick={()=>handelCreate(entitatId)}
                        color={'primary'}>{t('page.permision.action.new.label')}</ToolbarButton>,
                },
            ]}
            toolbarHideCreate
        />
        {contentCreate}
        {contentModify}
    </>
}

export const PermisEntitatPage = () => {
    const {t} = useTranslation();

    return <GridPage>
        <ScreenFrame icon={icons.permis} title={t('page.user.menu.permisos')}>
            <PermisEntitatGrid />
        </ScreenFrame>
    </GridPage>
}
const usePermisEntitatGrid = (refresh?: () => void) => {
    const {t} = useTranslation();
    const [entity, setEntity] = useState<any>();
    const [open, setOpen] = useState<any>();

    const handleShow = (row:any) => {
        setEntity(row);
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
            title={`${t('page.user.menu.permisos')}: ${entity?.nom}`}
            componentProps={{ fullWidth: true, maxWidth: 'xl' }}
        >
            <Load value={entity}>
                <PermisEntitatGrid id={entity?.id}/>
            </Load>
        </MuiDialog>

    return {
        handleShow,
        handleClose,
        dialog,
    }
}
export default usePermisEntitatGrid;
