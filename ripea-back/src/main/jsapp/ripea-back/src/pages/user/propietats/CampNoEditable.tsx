import React from 'react';
import { Box, Icon } from '@mui/material';
import { alpha, type Theme } from '@mui/material/styles';
import { icons } from '../../../util/icons';

/** Gris del fons: un vel sobre el paper, perquè serveixi als temes clar i foscos. */
const fons = (theme: Theme) =>
    theme.palette.mode === 'dark' ? alpha(theme.palette.common.white, 0.08) : alpha(theme.palette.common.black, 0.05);

const vora = (theme: Theme) =>
    alpha(theme.palette.mode === 'dark' ? theme.palette.common.white : theme.palette.common.black, 0.23);

/**
 * Envolta un camp de només lectura: fons gris i cadenat, amb el text del color normal perquè es
 * llegeixi bé. El camp ha de ser `readOnly`
 */
export const CampNoEditable: React.FC<React.PropsWithChildren<{ motiu: string }>> = ({ motiu, children }) => (
    <Box
        sx={(theme) => ({
            position: 'relative',
            '& .MuiOutlinedInput-root': { backgroundColor: fons(theme), paddingRight: '40px' },
            // En passar-hi per sobre la vora no es ressalta, com sí que fan els camps editables
            '& .MuiOutlinedInput-root:hover:not(.Mui-focused) .MuiOutlinedInput-notchedOutline': {
                borderColor: vora(theme),
            },
            '& .MuiSelect-icon': { display: 'none' },
            // Les caselles no tenen caixa pròpia: se'ls en dibuixa una igual que la dels altres camps
            '& .MuiFormControl-root:has(> .MuiFormControlLabel-root)': { width: '100%' },
            '& .MuiFormControlLabel-root': {
                margin: 0,
                height: '40px',
                border: '1px solid',
                borderColor: vora(theme),
                borderRadius: 1,
                backgroundColor: fons(theme),
            },
            '& .MuiCheckbox-root': { cursor: 'default' },
        })}
    >
        {children}
        <Icon
            fontSize="small"
            role="img"
            aria-hidden={false}
            aria-label={motiu}
            title={motiu}
            // Centrat dins la caixa del camp (40px d'alçada amb `size="small"`)
            sx={{ position: 'absolute', top: '10px', right: '12px', color: 'text.primary' }}
        >
            {icons.bloquejat}
        </Icon>
    </Box>
);

export default CampNoEditable;
