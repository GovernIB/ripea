package es.caib.ripea.service.intf.model;

import es.caib.ripea.service.intf.base.annotation.ResourceConfig;
import es.caib.ripea.service.intf.base.model.BaseResource;
import es.caib.ripea.service.intf.base.model.ResourceReference;
import es.caib.ripea.service.intf.dto.ExtendedPermissionEnum;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;

@Getter
@Setter
@NoArgsConstructor
@FieldNameConstants
@ResourceConfig(
        quickFilterFields = { "codi", "nom" },
        descriptionField = "nom"
)
public class AclEntryResource extends BaseResource<Long> {

    private ResourceReference<AclObjIdentityResource, Long> aclObjectIdentity;
    private ResourceReference<AclSidResource, Long> sid;
    private Integer order;
    private ExtendedPermissionEnum mask;
    private Boolean granting;

    private boolean auditSuccess = false;
    private boolean auditFailure = false;
}