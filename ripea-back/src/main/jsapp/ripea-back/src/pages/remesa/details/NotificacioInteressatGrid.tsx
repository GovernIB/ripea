import {useState} from "react";
import {MuiDialog} from "reactlib";
import {useTranslation} from "react-i18next";
import {formatDate} from "../../../util/dateUtils.ts";
import * as builder from "../../../util/springFilterUtils.ts";
import useNotificacioInteressatActions from "./NotificacioInteressatActions.tsx";
import StyledMuiGrid from "../../../components/StyledMuiGrid.tsx";
import Load from "../../../components/Load.tsx";
import GridDialogBody, {gridDialogProps} from "../../../components/GridDialogBody.tsx";
import { useCloseDialogButtons } from "@src/util/buttonsOverride.tsx";
import {InteressatsCell} from '@src/components/PersonaCell.tsx';

// La perspectiva DETAIL porta les dades de l'interessat i del seu representant per separat
const interessatAmbRepresentant = (row: any) => {
    const {interessatInfo, representantInfo} = row ?? {};
    return [
        interessatInfo && {...interessatInfo, representant: representantInfo && {id: representantInfo.id}},
        representantInfo && {...representantInfo, esRepresentant: true},
    ].filter(Boolean);
};

const columns = [
    {
        field: 'interessat',
        flex: 1,
        renderCell: (params: any) => <InteressatsCell interessats={interessatAmbRepresentant(params?.row)} />,
    },
    {
        field: 'enviamentDatatEstat',
        flex: 0.5,
    },
    {
        field: 'registreNumeroFormatat',
        flex: 0.75,
    },
    {
        field: 'registreData',
        flex: 1,
        valueFormatter: (value: any) => formatDate(value)
    },
	{
	    field: 'registreEstat',
	    flex: 0.5,
	},
]

const useNotificacioInteressatGrid = (expedient: any, refresh?: () => void) => {
    const { t } = useTranslation();
    const [open, setOpen] = useState(false);
    const [entity, setEntity] = useState<any>();

    const {actions, components} = useNotificacioInteressatActions(entity, expedient, refresh);

    const handleOpen = (_id:any, row:any) => {
        setEntity(row);
        setOpen(true);
    }

    const handleClose = (reason?: string) => {
        if(reason !== 'backdropClick') {
            setEntity(undefined);
            setOpen(false);
        }
    };

    const closeButtons = useCloseDialogButtons('close');
    const dialog =
        <MuiDialog
            open={open}
            title={t('page.notificacio.action.notificacioInteressat.title')}
            closeCallback={handleClose}
            componentProps={gridDialogProps('lg')}
            buttons={closeButtons}
            buttonCallback={(value :any) :void=>{
                if (value=='close') {
                    handleClose();
                }
            }}
        >
            <Load value={entity}>
            <GridDialogBody>
            <StyledMuiGrid
                resourceName={'documentEnviamentInteressatResource'}
                perspectives={['DETAIL']}
                columns={columns}
                filter={builder.and(builder.eq('notificacio.id', entity?.id))}
                staticSortModel={[{field: 'id', sort: 'asc'}]}
                disableColumnSorting
                readOnly
                autoHeight

                rowAdditionalActions={actions}
            />
            </GridDialogBody>
            </Load>
            {components}
        </MuiDialog>

    return {
        handleOpen,
        handleClose,
        dialog,
    }
}
export default useNotificacioInteressatGrid;
