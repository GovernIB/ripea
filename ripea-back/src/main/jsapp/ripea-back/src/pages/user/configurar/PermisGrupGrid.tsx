import {useTranslation} from "react-i18next";
import {
    MuiDialog,
    useMuiDataGridApiRef,
} from "reactlib";
import StyledMuiGrid, {ToolbarButton} from "../../../components/StyledMuiGrid.tsx";
import {useEffect, useState} from "react";
import {setTitlePage} from "../../../TitleHeaderConfigurator.tsx";
import {usePermisGrupCreate, usePermisActions} from "../actions/ModifyPermis.tsx";
import {PermisSidCell} from '@src/components/PersonaCell.tsx';
import Load from "@src/components/Load.tsx";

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
]

const PermisGrupGrid = ({id}:any) => {
    const {t} = useTranslation();
    const gridApiRef = useMuiDataGridApiRef();

    const refresh = () => {
        gridApiRef?.current?.refresh?.();
    }

    const { eliminar } = usePermisActions(refresh)
    const { handleShow: handelCreate, content: contentCreate } = usePermisGrupCreate(refresh);
    const actions = [
        {
            label: t('common.delete'),
            icon: "delete",
            showInMenu: false,
            onClick: (permisId:any) => eliminar(permisId, {
                classType: 'GRUP',
                objectId: id,
            }),
        },
    ]

    useEffect(() => {
        setTitlePage('page.user.menu.grupPermis')
    }, []);

    return <>
        <StyledMuiGrid
            apiRef={gridApiRef}
            resourceName={"aclSidResource"}
            persistentStateActive={false}
            popupEditUpdateActive
            columns={columns}
            sortModel={sortModel}
            namedQueries={[`GRUP#${id}`]}
            perspectives={[`PERMISION#GRUP#${id}`]}
            rowAdditionalActions={actions}
            toolbarElementsWithPositions={[
                {
                    position: 3,
                    element: <ToolbarButton
                        title={t('common.nouPermis')}
                        icon={'add'}
                        onClick={()=>handelCreate(id)}
                        color={'primary'}>{t('common.nouPermis')}</ToolbarButton>,
                },
            ]}
            toolbarHideCreate
        />
        {contentCreate}
    </>
}
const usePermisGrupGrid = (refresh?: () => void) => {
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
            title={`${t('page.user.menu.grupPermis')}: ${entity?.descripcio}`}
            componentProps={{ fullWidth: true, maxWidth: 'xl' }}
        >
            <Load value={entity}>
                <PermisGrupGrid id={entity?.id}/>
            </Load>
        </MuiDialog>

    return {
        handleShow,
        handleClose,
        dialog,
    }
}
export default usePermisGrupGrid;
