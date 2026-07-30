package com.uglyeagle;

import jakarta.annotation.Priority;
import org.apache.causeway.applib.annotation.*;
import org.apache.causeway.applib.services.repository.RepositoryService;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.util.List;

@Named("assets.Assets")
@DomainService
@Priority(PriorityPrecedence.EARLY)
public class Assets {

    private final RepositoryService repositoryService;
    private final AssetRepository assetRepository;

    @Inject
    public Assets(final RepositoryService repositoryService, final AssetRepository assetRepository) {
        this.repositoryService = repositoryService;
        this.assetRepository = assetRepository;
    }

    @Action(semantics = SemanticsOf.NON_IDEMPOTENT)
    @ActionLayout(promptStyle = PromptStyle.DIALOG_MODAL)
    public Asset create(
            @ParameterLayout(named = "Type") final AssetType type,
            @Parameter(maxLength = 80)
            @ParameterLayout(named = "Serial number") final String serialNumber) {
        return repositoryService.persist(new Asset(type, serialNumber.trim()));
    }

    @MemberSupport
    public String validate1Create(final String serialNumber) {
        if (serialNumber == null || serialNumber.isBlank()) {
            return "Serial number is required";
        }
        return assetRepository.findBySerialNumberIgnoreCase(serialNumber.trim()).isPresent()
                ? "An asset with this serial number already exists" : null;
    }

    @Action(semantics = SemanticsOf.SAFE)
    public List<Asset> listAll() {
        return assetRepository.findAllByOrderBySerialNumberAsc();
    }
}