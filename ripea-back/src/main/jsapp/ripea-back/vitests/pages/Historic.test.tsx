import { describe, it, expect, vi, beforeEach } from 'vitest';
import { act, render, screen, waitFor } from '@testing-library/react';
import useHistoric, { HistoricContingutTipusEnum } from '@src/pages/Historic';

const apiFind = vi.fn();

vi.mock('react-i18next', () => ({
    useTranslation: () => ({ t: (key: string) => key }),
}));

vi.mock('reactlib', () => ({
    useResourceApiService: () => ({ isReady: true, find: apiFind, getOne: vi.fn() }),
    BasePage: ({ children }: any) => <div>{children}</div>,
    MuiDialog: ({ open, children }: any) => (open ? <div>{children}</div> : null),
}));

vi.mock('@src/components/StyledMuiGrid', () => ({ default: () => null }));
vi.mock('@src/components/CardData', () => ({ DetailCard: () => null, DetailCardContent: () => null }));
vi.mock('@src/components/PersonaCell', () => ({ UsuariCell: () => null }));
vi.mock('@src/util/buttonsOverride', () => ({ useCloseDialogButtons: () => [] }));

let obrir: (id: any, row: any) => void;
const Historic = ({ contingutTipus }: any) => {
    const { handleOpen, dialog } = useHistoric(contingutTipus);
    obrir = handleOpen;
    return dialog;
};

const obrirHistoric = (row: any, contingutTipus?: string) => {
    render(<Historic contingutTipus={contingutTipus} />);
    act(() => obrir(row.id, row));
};

const pipellaMoviments = () => screen.getByRole('tab', { name: /page\.contingut\.tabs\.move/ });

const ambMoviments = (totalElements: number) =>
    apiFind.mockResolvedValue({ rows: [], page: { totalElements } });

describe('useHistoric - pipella de moviments', () => {

    beforeEach(() => {
        apiFind.mockReset();
    });

    it('mostra els moviments reals encara que la fila porti numMoviments a 0', async () => {
        ambMoviments(1);
        obrirHistoric({ id: 12, numMoviments: 0 });

        await waitFor(() => expect(pipellaMoviments()).toHaveTextContent('1'));
        expect(pipellaMoviments()).toBeEnabled();
        expect(apiFind).toHaveBeenCalledWith(expect.objectContaining({ filter: 'contingut.id:12' }));
    });

    it('desactiva la pipella amb un 0 quan no hi ha cap moviment', async () => {
        ambMoviments(0);
        obrirHistoric({ id: 12 });

        await waitFor(() => expect(pipellaMoviments()).toBeDisabled());
        expect(pipellaMoviments()).toHaveTextContent('0');
    });

    it('deixa la pipella activa i sense comptador si no es poden comptar', async () => {
        apiFind.mockRejectedValue(new Error('error'));
        obrirHistoric({ id: 12, numMoviments: 0 });

        await waitFor(() => expect(apiFind).toHaveBeenCalled());
        expect(pipellaMoviments()).toBeEnabled();
        expect(pipellaMoviments()).not.toHaveTextContent('0');
    });

    it('no mostra la pipella als procediments', () => {
        obrirHistoric({ id: 12 }, HistoricContingutTipusEnum.METANODE);

        expect(screen.queryByRole('tab', { name: /page\.contingut\.tabs\.move/ })).toBeNull();
        expect(apiFind).not.toHaveBeenCalled();
    });
});
