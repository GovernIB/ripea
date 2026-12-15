import {useTranslation} from "react-i18next";
import {
    MuiDialog,
    useMuiDataGridApiRef, useResourceApiService,
} from "reactlib";
import StyledMuiGrid, {ToolbarButton} from "../../../components/StyledMuiGrid.tsx";
import {Box, Icon, Typography} from "@mui/material";
import {useEffect, useMemo, useState} from "react";
import {
    usePermisActions,
    usePermisMetaExpedientNodeCreate,
    usePermisMetaExpedientNodeModify,
    usePermisMetaExpedientOrganCreate, usePermisMetaExpedientOrganModify
} from "../actions/ModifyPermis.tsx";
import Load from "../../../components/Load.tsx";
import {PermisSidCell} from '@src/components/PersonaCell.tsx';

// MetaExpedientOrgan
const PermisMetaExpedientOrganGrid = (props:any) => {
    const { id, esErronea } = props;
    const {t} = useTranslation();
    const gridApiRef = useMuiDataGridApiRef();

    const refresh = () => {
        gridApiRef?.current?.refresh?.();
    }

    const columnsOrgan = useMemo(() => [
        {
            field: 'principal',
            headerName: t('page.permision.grid.principal'),
            flex: 1,
        },
        {
            field: 'sid',
            headerName: t('page.permision.grid.sid'),
            flex: 1,
            renderCell: (params:any) => <PermisSidCell {...params?.row} />,
        },
        {
            field: 'create',
            headerName: t('page.permision.grid.create'),
            flex: 0.5,
            sortable: false,
            renderCell: (params:any) => (params?.row?.create && <Icon>check</Icon>),
        },
        {
            field: 'read',
            headerName: t('page.permision.grid.read'),
            flex: 0.5,
            sortable: false,
            renderCell: (params:any) => (params?.row?.read && <Icon>check</Icon>),
        },
        {
            field: 'write',
            headerName: t('page.permision.grid.write'),
            flex: 0.5,
            sortable: false,
            renderCell: (params:any) => (params?.row?.write && <Icon>check</Icon>),
        },
        {
            field: 'delete',
            headerName: t('page.permision.grid.delete'),
            flex: 0.5,
            sortable: false,
            renderCell: (params:any) => (params?.row?.delete && <Icon>check</Icon>),
        },
        {
            field: 'estadistic',
            headerName: t('page.permision.grid.estadistic'),
            flex: 0.5,
            sortable: false,
            renderCell: (params:any) => (params?.row?.estadistic && <Icon>check</Icon>),
        },
    ], [t]);

    const { apiIsReady, eliminar } = usePermisActions(refresh)
    const { handleShow: handelCreate, content: contentCreate } = usePermisMetaExpedientOrganCreate(refresh);
    const { handleShow: handelModify, content: contentModify } = usePermisMetaExpedientOrganModify(refresh);
    const actions = [
        {
            label: t('common.update'),
            icon: "edit",
            showInMenu: true,
            onClick: (_rowId:any, row:any) => handelModify(undefined, row, {
                procedimentId: id,
                organGestor: row?.organGestor
            }),
            hidden: (row:any) => !row?.pareId || esErronea,
        },
        {
            label: t('common.delete'),
            icon: "delete",
            showInMenu: !esErronea,
            onClick: (_rowId:any, row:any) => eliminar(row?.originalId, {
                classType: 'MET_EXP_ORG',
                procedimentId: id,
                organGestor: row?.organGestor
            }),
            hidden: (row:any) => !row?.pareId,
        },
    ]

    return <Load value={apiIsReady}>
        <StyledMuiGrid
            autoHeight
            apiRef={gridApiRef}
            resourceName={"aclObjIdentityResource"}
            columns={columnsOrgan}
            namedQueries={[`MET_EXP_ORG#${id}`]}
            perspectives={[`SID`]}
            disableColumnSorting

            rowAdditionalActions={actions}
            toolbarElementsWithPositions={[
                ...(esErronea ? [{
                    position: 0,
                    element: <Box sx={{display: 'flex', alignItems: 'center', gap: 0.5, mr: 1}}>
                        <Icon color={"error"} fontSize={"small"}>error</Icon>
                        <Typography variant={"subtitle1"} color={"error"}>{t('page.permision.errorPermisosTitle')}</Typography>
                    </Box>,
                }] : []),
                {
                    position: 3,
                    element: <ToolbarButton title={t('page.permision.action.new.label')} icon={'add'}
                                            onClick={()=>handelCreate(undefined, {}, {procedimentId: id})}
                                            hidden={esErronea}
                                            color={'primary'}>{t('page.permision.action.new.label')}</ToolbarButton>,
                },
            ]}

            treeData
            groupingColDef={{
                headerName: t('page.permision.grid.organGestor'),
                flex: 1.5,
                valueFormatter: (_value: any, row: any) => {
                    return (row?.pareId)
                        ?'' // ?row?.principal + " - " + row?.sid
                        :row?.organGestor?.description;
                },
            }}
            rowsTransformer={(_rows: any) => {
                if (!_rows) return [];
                const additionalRows: any[] = _rows;
                if (_rows!=null){
                    for (const row of _rows) {
                        for (const sid of (row?.sids ?? [])) {
                            const newId = row?.id+"-"+sid.id
                            if (!additionalRows.map((b) => b.id).includes(newId)) {
                                additionalRows.push({
                                    ...sid,
                                    pareId: row?.id,
                                    originalId: sid.id,
                                    id: newId,
                                })
                            }
                        }
                    }
                }
                return additionalRows;
            }}
            getTreeDataPath={(row: any): string[] => {
                return !!row?.pareId ?[`${row?.pareId}`,`${row.id}`]:[`${row.id}`];
            }}
            isGroupExpandedByDefault={()=>true}
            readOnly
        />
        {contentCreate}
        {contentModify}
    </Load>
}

// MetaExpedientNode
const sortModelNode: any = [{field: 'sid', sort: 'asc'}]
const columnsNode = [
    {
        field: 'principal',
        flex: 1,
    },
    {
        field: 'sid',
        flex: 1,
        renderCell: (params:any) => <PermisSidCell {...params?.row} />,    },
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
        renderCell: (params:any) => (params?.row?.read && <Icon>check</Icon>),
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
        field: 'estadistic',
        flex: 0.5,
        sortable: false,
        renderCell: (params:any) => (params?.row?.estadistic && <Icon>check</Icon>),
    },
]
const PermisMetaExpedientNodeGrid = (props:any) => {
    const { id, esErronea } = props;
    const {t} = useTranslation();
    const gridApiRef = useMuiDataGridApiRef();

    const refresh = () => {
        gridApiRef?.current?.refresh?.();
    }

    const { eliminar } = usePermisActions(refresh)
    const { handleShow: handelCreate, content: contentCreate } = usePermisMetaExpedientNodeCreate(refresh);
    const { handleShow: handelModify, content: contentModify } = usePermisMetaExpedientNodeModify(refresh);
    const actions = [
        {
            label: t('common.update'),
            icon: "edit",
            showInMenu: true,
            onClick: (_rowId:any, row:any) => handelModify(id, row),
            hidden: esErronea
        },
        {
            label: t('common.delete'),
            icon: "delete",
            showInMenu: !esErronea,
            onClick: (rowId:any) => eliminar(rowId, {
                classType: 'MET_NOD',
                objectId: id,
            }),
        },
    ]

    return <>
        <StyledMuiGrid
            autoHeight
            apiRef={gridApiRef}
            resourceName={"aclSidResource"}
            persistentStateActive={false}
            columns={columnsNode}
            sortModel={sortModelNode}
            namedQueries={[`MET_NOD#${id}`]}
            perspectives={[`PERMISION#MET_NOD#${id}`]}

            rowAdditionalActions={actions}
            toolbarElementsWithPositions={[
                ...(esErronea ? [{
                    position: 0,
                    element: <Box sx={{display: 'flex', alignItems: 'center', gap: 0.5, mr: 1}}>
                        <Icon color={"error"} fontSize={"small"}>error</Icon>
                        <Typography variant={"subtitle1"} color={"error"}>{t('page.permision.errorPermisosTitle')}</Typography>
                    </Box>,
                }] : []),
                {
                    position: 3,
                    element: <ToolbarButton
                        title={t('page.permision.action.new.label')}
                        icon={'add'}
                        onClick={()=>handelCreate(id)}
                        hidden={esErronea}
                        color={'primary'}>{t('page.permision.action.new.label')}</ToolbarButton>,
                },
            ]}
            readOnly
        />
        {contentCreate}
        {contentModify}
    </>
}

const perspectives = ["PERMISOS"];
const PermisMetaExpedientGrid = ({id}:any)=> {
    const {
        isReady: apiIsReady,
        getOne: apiGetOne,
    } = useResourceApiService('metaExpedientResource');
    const [entity, setEntity] = useState<any>();

    useEffect(() => {
        if(apiIsReady && id){
            apiGetOne(id, {perspectives})
                .then((app) => setEntity(app))
            // .catch((error) => {
            //     handleClose()
            //     temporalMessageShow(null, error?.message, 'error');
            // });
        } else {
            setEntity(undefined)
        }
    }, [apiIsReady, id]);

    return <Load value={entity}>
        {/*<ScreenFrame icon={icons.permis} title={t('page.user.menu.procedimentPermis', {nom: entity?.nom})}*/}
        {/*          actions={<Button variant="outlined" onClick={()=>navigate('/metaExpedient')}>*/}
        {/*              <Icon>arrow_back</Icon>*/}
        {/*              {t('common.back')}*/}
        {/*          </Button>}>*/}
            {(entity?.procedimentComu || entity?.errorPermisos) &&
                <PermisMetaExpedientOrganGrid id={id} esErronea={!entity?.procedimentComu && entity?.errorPermisos}/>
            }
            {(!entity?.procedimentComu || entity?.errorPermisos) &&
                <Box sx={{mt: entity?.errorPermisos ? 3 : 0}}>
                    <PermisMetaExpedientNodeGrid id={id} esErronea={entity?.procedimentComu && entity?.errorPermisos}/>
                </Box>
            }
        {/*</ScreenFrame>*/}
    </Load>
}
const usePermisMetaExpedientGrid = (refresh?: () => void) => {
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
            title={t('page.user.menu.procedimentPermis', {nom: entity?.nom})}
            componentProps={{ fullWidth: true, maxWidth: 'xl' }}
        >
            <Load value={entity}>
                <PermisMetaExpedientGrid id={entity?.id}/>
            </Load>
        </MuiDialog>

    return {
        handleShow,
        handleClose,
        dialog,
    }
}
export default usePermisMetaExpedientGrid;
