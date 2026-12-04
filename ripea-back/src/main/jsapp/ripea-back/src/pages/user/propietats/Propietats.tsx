import React, { useCallback, useEffect } from 'react';
import { useTranslation } from 'react-i18next';
import { useDebounce } from 'reactlib';
import { PropietatsGroups } from './PropietatsGroups.tsx';
import { PropietatsProps } from './PropietatsProps.tsx';
import { TextField, InputAdornment, Icon, IconButton, Box, Button } from '@mui/material';
import { GridPage, useBaseAppContext, useResourceApiService } from 'reactlib';
import { ScreenFrame } from '../../../components/ScreenFrame.tsx';
import { icons } from '../../../util/icons.ts';
import { useParams } from 'react-router-dom';
import Load from '../../../components/Load.tsx';
import { setTitlePage } from '../../../TitleHeaderConfigurator.tsx';
import { MAIN_GAP, SCREEN_GRID_MIN_HEIGHT } from '../../../util/layout.ts';

const PropietatsQuickFilter: React.FC<{ onChange: (quickFilter: string | undefined) => void }> = (props) => {
    const { onChange } = props;
    // const { t } = useTranslation();
    const [quickFilter, setQuickFilter] = React.useState<string>('');
    const quickFilterDebounced = useDebounce(quickFilter);
    React.useEffect(() => {
        onChange?.(quickFilterDebounced);
    }, [quickFilterDebounced]);
    return (
        <TextField
            value={quickFilter}
            onChange={(event) => setQuickFilter(event.target.value)}
            // label={t('page.propietats.find')}
            variant="outlined"
            // fullWidth
            size="small"
            slotProps={{
                input: {
                    startAdornment: (
                        <InputAdornment position="start">
                            <Icon fontSize="small">search</Icon>
                        </InputAdornment>
                    ),
                    endAdornment: quickFilter && (
                        <InputAdornment position="end">
                            <IconButton size="small" onClick={() => setQuickFilter('')}>
                                <Icon fontSize="inherit">clear</Icon>
                            </IconButton>
                        </InputAdornment>
                    ),
                },
            }}
        />
    );
};

// Arbre i detall ocupen l'alçada que sobra a la pantalla i cada un fa el seu scroll per dins
const PropietatsColumnes: React.FC<{ arbre: React.ReactNode; detall: React.ReactNode }> = (props) => {
    const { arbre, detall } = props;
    return (
        <Box sx={{ display: 'flex', gap: MAIN_GAP + 'px', flex: '1 1 0', minHeight: SCREEN_GRID_MIN_HEIGHT + 'px' }}>
            <Box sx={{ flex: '0 0 25%', overflow: 'auto', border: '1px solid', borderColor: 'divider', borderRadius: 1 }}>
                {arbre}
            </Box>
            <Box sx={{ flex: '1 1 0', minWidth: 0 }}>{detall}</Box>
        </Box>
    );
};

export const Propietats: React.FC = () => {
    const { t } = useTranslation();
    const [quickFilter, setQuickFilter] = React.useState<string>();
    const [selectedGroup, setSelectedGroup] = React.useState<any>();

    const { isReady: apiIsReady, artifactAction: apiAction } = useResourceApiService('configResource');
    const { temporalMessageShow } = useBaseAppContext();

    const sync = useCallback(() => {
        if (apiIsReady) {
            apiAction(undefined, { code: 'SYNC_JBOSS' })
                .then(() => {
                    temporalMessageShow(null, t('page.propietats.action.sync.ok'), 'success');
                })
                .catch((error) => {
                    temporalMessageShow(null, error?.message, 'error');
                });
        }
    }, [apiIsReady]);

    return (
        <GridPage>
            <ScreenFrame
                icon={icons.propietat}
                title={t('page.user.menu.props')}
                actions={
                    <>
                        <PropietatsQuickFilter onChange={setQuickFilter} />
                        <Button variant="outlined" size="small" sx={{ borderRadius: '4px' }} onClick={sync}>
                            <Icon>{icons.sincronitza}</Icon>
                            {t('page.propietats.action.sync.label')}
                        </Button>
                    </>
                }
            >
                <PropietatsColumnes
                    arbre={<PropietatsGroups quickFilter={quickFilter} onChange={setSelectedGroup} />}
                    detall={<PropietatsProps group={selectedGroup} quickFilter={quickFilter} />}
                />
            </ScreenFrame>
        </GridPage>
    );
};

export const PropietatsByEntitat: React.FC = () => {
    const { t } = useTranslation();
    const { id } = useParams();
    const [entity, setEntity] = React.useState<any>();
    const [quickFilter, setQuickFilter] = React.useState<string>();
    const [selectedGroup, setSelectedGroup] = React.useState<any>();

    const { isReady: apiIsReady, getOne: apiGetOne } = useResourceApiService('entitatResource');
    const { temporalMessageShow } = useBaseAppContext();

    useEffect(() => {
        if (apiIsReady) {
            apiGetOne(id)
                .then((response) => setEntity(response))
                .catch((error) => {
                    temporalMessageShow(null, error?.message, 'error');
                });
        }
    }, [apiIsReady]);

    useEffect(() => {
        if (entity) {
            setTitlePage(`${t('page.user.menu.props')} - ${entity?.nom}`);
        }
    }, [entity]);

    return (
        <GridPage>
            <ScreenFrame
                icon={icons.propietat}
                title={`${t('page.user.menu.props')} - ${entity?.nom}`}
                actions={<PropietatsQuickFilter onChange={setQuickFilter} />}
            >
                <Load value={entity}>
                    <PropietatsColumnes
                        arbre={<PropietatsGroups quickFilter={quickFilter} onChange={setSelectedGroup} />}
                        detall={
                            <PropietatsProps entitatCodi={entity?.codi} group={selectedGroup} quickFilter={quickFilter} />
                        }
                    />
                </Load>
            </ScreenFrame>
        </GridPage>
    );
};
