import * as builder from '../../../util/springFilterUtils.ts';
import StyledMuiFilter, { FILTER_BUTTONS_COLUMNS } from '../../../components/StyledMuiFilter.tsx';
import GridFormField from '../../../components/GridFormField.tsx';
import { useUserSession } from '../../../components/Session.tsx';

type ExecucioMassivaFilterData = {
    tipus?: string;
    createdDateInici?: string;
    createdDateFi?: string;
    createdBy?: { id?: string };
};

type ExecucioMassivaFilterProps = {
    onSpringFilterChange: (springFilter: string | undefined) => void;
};

const ExecucioMassivaFilterForm = () => {
    const { rol } = useUserSession();
    // Només l'administrador d'entitat veu les execucions d'altres usuaris, per a la resta, filtrar per creador no té sentit.
    const mostraCreador = rol.isAdmin;
    const size = (12 - FILTER_BUTTONS_COLUMNS.md) / (mostraCreador ? 4 : 3);

    return (
        <>
            <GridFormField size={{ xs: 12, sm: 6, md: size }} name="tipus" />
            <GridFormField size={{ xs: 12, sm: 6, md: size }} name="createdDateInici" type={'date'} />
            <GridFormField size={{ xs: 12, sm: 6, md: size }} name="createdDateFi" type={'date'} />
            <GridFormField size={{ xs: 12, sm: 6, md: size }} name="createdBy" hidden={!mostraCreador} />
        </>
    );
};

const springFilterBuilder = (data?: ExecucioMassivaFilterData) => {
    return builder.and(
        builder.eq('tipus', `'${data?.tipus}'`),
        builder.betweenDates('createdDate', data?.createdDateInici, data?.createdDateFi),
        builder.eq('createdBy', `'${data?.createdBy?.id}'`)
    );
};

export const ExecucioMassivaFilter = (props: ExecucioMassivaFilterProps) => {
    const { onSpringFilterChange } = props;

    return (
        <StyledMuiFilter
            resourceName={'execucioMassivaResource'}
            code={'FILTER_EXECUCIO_MASSIVA'}
            springFilterBuilder={springFilterBuilder}
            onSpringFilterChange={onSpringFilterChange}
            filterOnFieldEnterKeyPressed
        >
            <ExecucioMassivaFilterForm />
        </StyledMuiFilter>
    );
};
