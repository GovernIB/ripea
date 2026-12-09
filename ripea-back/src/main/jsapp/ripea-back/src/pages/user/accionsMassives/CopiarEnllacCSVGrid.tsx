import { GridPage, useMuiDataGridApiRef } from 'reactlib';
import { ScreenFrame } from '../../../components/ScreenFrame.tsx';
import { icons } from '../../../util/icons.ts';
import { useTranslation } from 'react-i18next';
import StyledMuiGrid from '../../../components/StyledMuiGrid.tsx';
import { useState } from 'react';
import { GridSortDirection } from '@mui/x-data-grid-pro';
import ContingutLink from '../../../components/ContingutLink.tsx';
import { EnviarPortafirmesFilter } from './EnviarPortafirmesGrid.tsx';
import { useActions } from '../../contingut/details/ContingutActions.tsx';
import { useMassiveActions } from '../../contingut/details/ContingutMassiveActions.tsx';
import {UsuariCell} from '@src/components/PersonaCell.tsx';
import { formatDate } from '../../../util/dateUtils.ts';

const namedQueriesCsv: string[] = ['MASSIU_ENLLAC_CSV'];
const perspectives: string[] = ['RESUM'];
const sortModel: any = [{ field: 'createdDate', sort: 'desc' }];
const columns = [
    {
        field: 'nom',
        flex: 0.8,
    },
    {
        field: 'metaDocument',
        flex: 0.6,
    },
    {
        field: 'expedient',
        flex: 0.6,
        renderCell: (params: any) => <ContingutLink id={params?.row?.expedient?.id}>{params?.formattedValue}</ContingutLink>,
    },
    {
        field: 'createdDate',
        flex: 0.4,
        valueFormatter: (value: any) => formatDate(value),
    },
    {
        field: 'createdByFullName',
        renderCell: (params: any) => <UsuariCell codi={params?.row?.createdBy} text={params?.row?.createdByFullName} />,
        flex: 0.6,
        sortProcessor: (_field: string, sort: GridSortDirection) => [{ field: 'createdBy', sort }],
    },
];

const CopiarEnllacCSVGrid = () => {
    const { t } = useTranslation();
    const apiRef = useMuiDataGridApiRef();
    const [springFilter, setSpringFilter] = useState<string>();

    const { getLinkCSV } = useActions();
    const { enllacCSV } = useMassiveActions();

    const actions = [
        {
            label: t('page.document.action.csv.label'),
            icon: 'file_copy',
            showInMenu: false,
            onClick: getLinkCSV,
        },
    ];
    const massiveActions = [
        {
            label: t('page.document.action.csv.label'),
            icon: 'file_copy',
            showInMenu: false,
            onClick: enllacCSV,
        },
    ];

    return (
        <GridPage>
            <ScreenFrame icon={icons.massiva} title={t('navigate.massiu.csv')}>
                <EnviarPortafirmesFilter sessionKey={'MASSIVE_CSV_FILTER'} onSpringFilterChange={setSpringFilter} />

                <StyledMuiGrid
                    apiRef={apiRef}
                    resourceName={'documentResource'}
                    persistentStateKey={'documentResource_massCopiarEnllacCsv'}
                    columns={columns}
                    filter={springFilter}
                    toolbarShowFilterCount
                    perspectives={perspectives}
                    sortModel={sortModel}
                    namedQueries={namedQueriesCsv}
                    rowAdditionalActions={actions}
                    toolbarMassiveActions={massiveActions}
                    toolbarHideCreate
                />
            </ScreenFrame>
        </GridPage>
    );
};
export default CopiarEnllacCSVGrid;
