package es.caib.ripea.service.intf.model;

import es.caib.ripea.service.intf.base.model.BaseAuditableResource;
import es.caib.ripea.service.intf.base.model.ResourceReference;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ContingutMovimentResource extends BaseAuditableResource<Long> {

//    private Long origenId;
//    private Long destiId;
    private String comentari;

    private ResourceReference<ContingutResource, Long> contingut;
    private ResourceReference<ContingutResource, Long> origen;
    private ResourceReference<ContingutResource, Long> desti;
    private ResourceReference<UsuariResource, String> remitent;
}