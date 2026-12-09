import { GridPage, useFormContext, useMuiDataGridApiRef } from 'reactlib';
import { ScreenFrame } from '../../../components/ScreenFrame.tsx';
import { icons } from '../../../util/icons.ts';
import { useTranslation } from 'react-i18next';
import TabComponent from '../../../components/TabComponent.tsx';
import { useState } from 'react';
import StyledMuiGrid from '../../../components/StyledMuiGrid.tsx';
import { formatDate } from '../../../util/dateUtils.ts';
import * as builder from '../../../util/springFilterUtils.ts';
import GridFormField from '../../../components/GridFormField.tsx';
import { Box } from '@mui/material';
import ContingutLink from '../../../components/ContingutLink.tsx';
import StyledMuiFilter, { FILTER_BUTTONS_COLUMNS } from '../../../components/StyledMuiFilter.tsx';
import { useActions as useDocumentActions } from '../../contingut/details/ContingutActions.tsx';
import { useMassiveActions as useDocumentMassiveActions } from '../../contingut/details/ContingutMassiveActions.tsx';
import { useActions as useExpedientActions } from '../../expedient/details/CommonActions.tsx';
import { useMassiveActions as useExpedientMassiveActions } from '../../expedient/details/ExpedientMassiveActions.tsx';
import { useUserSession } from '../../../components/Session.tsx';
import {
    useActions as useInteressatActions,
    useMassiveActions as useInteressatMassiveActions,
} from '../../interessats/details/InteressatActions.tsx';
import { useExecucioMassivaContingut } from '../actions/ExecucioMassivaGrid.tsx';
import {InteressatCell} from '@src/components/PersonaCell.tsx';

const sortModel: any = [{ field: 'createdDate', sort: 'desc' }];
const CustodiarPendentsFilterFrom = (props: any) => {
    const { filtrarExpedient = false } = props;
    const { data } = useFormContext();
    const { value: user } = useUserSession();
    const expedientFilter = builder.and(builder.eq('metaExpedient.id', data?.procediment?.id), builder.eq('grup.id', data?.grup?.id));
    // Els camps visibles es reparteixen una sola fila: 12 columnes menys les del bloc de botons del filtre
    const visibles = 4 + (user?.sessionScope?.isFiltreGrupsVisible ? 1 : 0) + (filtrarExpedient ? 1 : 0);
    const filtreSize = (12 - FILTER_BUTTONS_COLUMNS.md) / visibles;

    return (
        <>
            <GridFormField size={{ xs: 12, sm: 6, md: filtreSize }} name="procediment" />
            <GridFormField
                size={{ xs: 12, sm: 6, md: filtreSize }}
                name="grup"
                namedQueries={[`BY_PROCEDIMENT#${data?.procediment?.id}`]}
                disabled={!data?.procediment}
                hidden={!user?.sessionScope?.isFiltreGrupsVisible}
            />
            <GridFormField size={{ xs: 12, sm: 6, md: filtreSize }} hidden={!filtrarExpedient} name="expedient" filter={expedientFilter} />
            <GridFormField size={{ xs: 12, sm: 6, md: filtreSize }} name="nom" />
            <GridFormField size={{ xs: 12, sm: 6, md: filtreSize }} name="dataCreacioInici" type={'date'} />
            <GridFormField size={{ xs: 12, sm: 6, md: filtreSize }} name="dataCreacioFi" type={'date'} />
        </>
    );
};

const CustodiarPendentsFilter = (props: any) => {
    const { onSpringFilterChange, sessionKey, springFilterBuilder, filtrarExpedient = false } = props;
    return (
        <StyledMuiFilter
            resourceName={'expedientResource'}
            code={'MASSIVE_CUSTODIAR_FILTER'}
            sessionKey={sessionKey}
            springFilterBuilder={springFilterBuilder}
            onSpringFilterChange={onSpringFilterChange}
            filterOnFieldEnterKeyPressed
        >
            <CustodiarPendentsFilterFrom filtrarExpedient={filtrarExpedient} />
        </StyledMuiFilter>
    );
};

// Expedient
const springExpedientFilterBuilder = (data: any) => {
    return builder.and(
        builder.like('nom', data?.nom),
        builder.eq('metaExpedient.id', data?.procediment?.id),
        builder.eq('grup.id', data?.grup?.id),
        builder.betweenDates('createdDate', data?.dataCreacioInici, data?.dataCreacioFi)
    );
};

const namedQueriesExpedient: string[] = ['MASSIVE_ACTION_QUERY', 'MASSIVE_ARXIU_PENDENT'];
const perspectivesExpedient: string[] = ['EN_PROCES_CUSTODIAR'];
const expedientColumns = [
    {
        field: 'nom',
        flex: 1.5,
        renderCell: (params: any) => <ContingutLink id={params?.id}>{params?.formattedValue}</ContingutLink>,
    },
    {
        field: 'metaExpedient',
        flex: 1.5,
    },
    {
        field: 'createdDate',
        flex: 0.8,
        valueFormatter: (value: any) => formatDate(value),
    },
    {
        field: 'arxiuIntentData',
        flex: 0.8,
        valueFormatter: (value: any) => formatDate(value),
    },
];

const CustodiarExpedientsPendentsGrid = (props: any) => {
    const { handleDetail } = props;
    const { t } = useTranslation();
    const apiRef = useMuiDataGridApiRef();
    const [springFilter, setSpringFilter] = useState<string>();

    const refresh = () => {
        apiRef?.current?.refresh?.();
    };
    const { guardarArxiu } = useExpedientActions(refresh);
    const { guardarArxiu: guardarArxiuMassive } = useExpedientMassiveActions(refresh);

    const actions: any[] = [
        {
            label: t('page.contingut.action.custodiar.label'),
            icon: 'autorenew',
            showInMenu: false,
            onClick: guardarArxiu,
            hidden: (row: any) => row?.execucioMassivaCustodiarId,
        },
        {
            label: t('page.user.action.massives.pending'),
            icon: <Box sx={{ color: 'warning.main' }}>schedule</Box>,
            showInMenu: false,
            onClick: (_id: any, row: any) => handleDetail(row?.execucioMassivaCustodiarId),
            hidden: (row: any) => !row?.execucioMassivaCustodiarId,
        },
    ];
    const massiveActions = [
        {
            label: t('page.contingut.action.custodiar.label'),
            icon: 'autorenew',
            showInMenu: false,
            onClick: guardarArxiuMassive,
        },
    ];

    return (
        <GridPage autoHeight>
            <CustodiarPendentsFilter
                sessionKey={'MASSIVE_CUSTODIAR_EXPEDIENT_FILTER'}
                springFilterBuilder={springExpedientFilterBuilder}
                onSpringFilterChange={setSpringFilter}
            />

            <StyledMuiGrid
                autoHeight
                apiRef={apiRef}
                resourceName={'expedientResource'}
                persistentStateKey={'expedientResource_massCustodiarPendents'}
                columns={expedientColumns}
                filter={springFilter}
                toolbarShowFilterCount
                sortModel={sortModel}
                perspectives={perspectivesExpedient}
                namedQueries={namedQueriesExpedient}
                rowAdditionalActions={actions}
                toolbarMassiveActions={massiveActions}
                isRowSelectable={(params: any) => !params?.row?.execucioMassivaCustodiarId}
                toolbarHideCreate
            />
        </GridPage>
    );
};

// Document
const namedQueriesDocument: string[] = ['MASSIU_PENDENT_ARXIU'];
const perspectivesDocument = ['PROCEDIMENT', 'EN_PROCES_CUSTODIAR'];
const springDocumentFilterBuilder = (data: any) => {
    return builder.and(
        builder.like('nom', data?.nom),
        builder.eq('expedient.metaExpedient.id', data?.procediment?.id),
        builder.eq('expedient.grup.id', data?.grup?.id),
        builder.eq('expedient.id', data?.expedient?.id),
        builder.betweenDates('createdDate', data?.dataCreacioInici, data?.dataCreacioFi)
    );
};

const documentColumns = [
    {
        field: 'nom',
        flex: 1,
    },
    {
        field: 'expedient',
        flex: 1.5,
        renderCell: (params: any) => <ContingutLink id={params?.row?.expedient?.id}>{params?.formattedValue}</ContingutLink>,
    },
    {
        field: 'metaExpedient',
        flex: 1.5,
    },
    {
        field: 'createdDate',
        flex: 0.8,
        valueFormatter: (value: any) => formatDate(value),
    },
    {
        field: 'arxiuIntentData',
        flex: 0.8,
        valueFormatter: (value: any) => formatDate(value),
    },
];

const CustodiarDocumentsPendentsGrid = (props: any) => {
    const { handleDetail } = props;
    const { t } = useTranslation();
    const apiRef = useMuiDataGridApiRef();
    const [springFilter, setSpringFilter] = useState<string>();

    const refresh = () => {
        apiRef?.current?.refresh?.();
    };

    const { guardarArxiu } = useDocumentActions(refresh);
    const { guardarArxiu: guardarArxiuMassive } = useDocumentMassiveActions(refresh);

    const actions: any[] = [
        {
            label: t('page.contingut.action.custodiar.label'),
            icon: 'autorenew',
            showInMenu: false,
            onClick: guardarArxiu,
            hidden: (row: any) => row?.execucioMassivaCustodiarId,
        },
        {
            label: t('page.user.action.massives.pending'),
            icon: <Box sx={{ color: 'warning.main' }}>schedule</Box>,
            showInMenu: false,
            onClick: (_id: any, row: any) => handleDetail(row?.execucioMassivaCustodiarId),
            hidden: (row: any) => !row?.execucioMassivaCustodiarId,
        },
    ];
    const massiveActions = [
        {
            label: t('page.contingut.action.custodiar.label'),
            icon: 'autorenew',
            showInMenu: false,
            onClick: guardarArxiuMassive,
        },
    ];

    return (
        <GridPage autoHeight>
            <CustodiarPendentsFilter
                sessionKey={'MASSIVE_CUSTODIAR_DOCUMENT_FILTER'}
                springFilterBuilder={springDocumentFilterBuilder}
                onSpringFilterChange={setSpringFilter}
                filtrarExpedient
            />

            <StyledMuiGrid
                autoHeight
                apiRef={apiRef}
                resourceName={'documentResource'}
                persistentStateKey={'documentResource_custodiarPendents'}
                columns={documentColumns}
                filter={springFilter}
                toolbarShowFilterCount
                sortModel={sortModel}
                namedQueries={namedQueriesDocument}
                perspectives={perspectivesDocument}
                rowAdditionalActions={actions}
                toolbarMassiveActions={massiveActions}
                isRowSelectable={(params: any) => !params?.row?.execucioMassivaCustodiarId}
                toolbarHideCreate
            />
        </GridPage>
    );
};

// Interessat
const namedQueriesInteressat: string[] = ['MASSIU_PENDENT_ARXIU'];
const perspectivesInteressat = ['PROCEDIMENT', 'EN_PROCES_CUSTODIAR'];
const springInteressatFilterBuilder = (data: any) => {
    return builder.and(
        builder.like('nom', data?.nom),
        builder.eq('expedient.metaExpedient.id', data?.procediment?.id),
        builder.eq('expedient.grup.id', data?.grup?.id),
        builder.eq('expedient.id', data?.expedient?.id),
        builder.betweenDates('createdDate', data?.dataCreacioInici, data?.dataCreacioFi)
    );
};

const interessatColumns = [
    {
        field: 'nom',
        flex: 1.5,
        // nomComplet: "nom" és buit a les persones jurídiques
        renderCell: (params: any) => <InteressatCell interessat={params?.row} />,
    },
    {
        field: 'expedient',
        flex: 1.5,
        renderCell: (params: any) => <ContingutLink id={params?.row?.expedient?.id}>{params?.formattedValue}</ContingutLink>,
    },
    {
        field: 'metaExpedient',
        flex: 1,
    },
    {
        field: 'createdDate',
        flex: 0.8,
        valueFormatter: (value: any) => formatDate(value),
    },
    {
        field: 'arxiuIntentData',
        flex: 0.8,
        valueFormatter: (value: any) => formatDate(value),
    },
];

const CustodiarInteressatsPendentsGrid = (props: any) => {
    const { handleDetail } = props;
    const { t } = useTranslation();
    const apiRef = useMuiDataGridApiRef();
    const [springFilter, setSpringFilter] = useState<string>();

    const refresh = () => {
        apiRef?.current?.refresh?.();
    };
    const { guardarArxiu } = useInteressatActions(refresh);
    const { guardarArxiu: guardarArxiuMassive } = useInteressatMassiveActions(refresh);

    const actions: any[] = [
        {
            label: t('page.contingut.action.custodiar.label'),
            icon: 'autorenew',
            showInMenu: false,
            onClick: guardarArxiu,
            hidden: (row: any) => row?.execucioMassivaCustodiarId,
        },
        {
            label: t('page.user.action.massives.pending'),
            icon: <Box sx={{ color: 'warning.main' }}>schedule</Box>,
            showInMenu: false,
            onClick: (_id: any, row: any) => handleDetail(row?.execucioMassivaCustodiarId),
            hidden: (row: any) => !row?.execucioMassivaCustodiarId,
        },
    ];
    const massiveActions = [
        {
            label: t('page.contingut.action.custodiar.label'),
            icon: 'autorenew',
            showInMenu: false,
            onClick: guardarArxiuMassive,
        },
    ];

    return (
        <GridPage autoHeight>
            <CustodiarPendentsFilter
                sessionKey={'MASSIVE_CUSTODIAR_INTERESSAT_FILTER'}
                springFilterBuilder={springInteressatFilterBuilder}
                onSpringFilterChange={setSpringFilter}
                filtrarExpedient
            />

            <StyledMuiGrid
                autoHeight
                apiRef={apiRef}
                resourceName={'interessatResource'}
                persistentStateKey={'interessatResource_custodiarPendents'}
                columns={interessatColumns}
                filter={springFilter}
                toolbarShowFilterCount
                sortModel={sortModel}
                perspectives={perspectivesInteressat}
                namedQueries={namedQueriesInteressat}
                rowAdditionalActions={actions}
                toolbarMassiveActions={massiveActions}
                isRowSelectable={(params: any) => !params?.row?.execucioMassivaCustodiarId}
                toolbarHideCreate
            />
        </GridPage>
    );
};

const CustodiarElementsPendentsGrid = () => {
    const { t } = useTranslation();
    const { handleOpen: handleContingutOpen, dialog: dialogContingut } = useExecucioMassivaContingut();

    const tabs = [
        {
            value: 'expedient',
            label: t('page.expedient.title'),
            content: <CustodiarExpedientsPendentsGrid handleDetail={handleContingutOpen} />,
        },
        {
            value: 'document',
            label: t('page.document.title'),
            content: <CustodiarDocumentsPendentsGrid handleDetail={handleContingutOpen} />,
        },
        {
            value: 'interessat',
            label: t('page.interessat.title'),
            content: <CustodiarInteressatsPendentsGrid handleDetail={handleContingutOpen} />,
        },
    ];

    return (
        <GridPage>
            <ScreenFrame icon={icons.monitoritzacio} title={t('navigate.massiu.seguimentArxiuPendents')}>
                <TabComponent tabs={tabs} variant="scrollable" />
                {dialogContingut}
            </ScreenFrame>
        </GridPage>
    );
};
export default CustodiarElementsPendentsGrid;
