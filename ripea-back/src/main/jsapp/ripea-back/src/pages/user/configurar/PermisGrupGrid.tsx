import {useTranslation} from "react-i18next";
import {
    useMuiDataGridApiRef,
} from "reactlib";
import StyledMuiGrid, {ToolbarButton} from "../../../components/StyledMuiGrid.tsx";
import {usePermisGrupCreate, usePermisActions} from "../actions/ModifyPermis.tsx";
import {PermisSidCell} from '@src/components/PersonaCell.tsx';
import usePermisDialog from "./usePermisDialog.tsx";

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
    return usePermisDialog({
        refresh,
        title: (grup: any) => `${t('page.user.menu.grupPermis')}: ${grup?.descripcio}`,
        content: (grup: any) => <PermisGrupGrid id={grup?.id}/>,
    });
}
export default usePermisGrupGrid;
