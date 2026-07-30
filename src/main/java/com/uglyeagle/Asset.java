package com.uglyeagle;

import jakarta.inject.Named;
import org.apache.causeway.applib.annotation.*;
import org.apache.causeway.applib.annotation.Parameter; // <-- Add this line
import org.apache.causeway.applib.jaxb.PersistentEntityAdapter;
import org.apache.causeway.applib.layout.LayoutConstants;
import org.apache.causeway.persistence.jpa.applib.integration.CausewayEntityListener;

import jakarta.persistence.*;
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;

@Entity
@Table(
        name = "Asset",
        uniqueConstraints = @UniqueConstraint(name = "Asset__serialNumber__UNQ", columnNames = "serial_number")
)
@EntityListeners(CausewayEntityListener.class)
@Named("assets.Asset")
@DomainObject
@DomainObjectLayout
@XmlJavaTypeAdapter(PersistentEntityAdapter.class)
public class Asset implements Comparable<Asset> {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private AssetType type;

    @Column(name = "serial_number", nullable = false, length = 80)
    private String serialNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private AssetStatus status;

    @Column(name = "assigned_to", length = 100)
    private String assignedTo;

    protected Asset() { }

    public Asset(final AssetType type, final String serialNumber) {
        this.type = type;
        this.serialNumber = serialNumber;
        this.status = AssetStatus.AVAILABLE;
    }

    @PropertyLayout(fieldSetId = LayoutConstants.FieldSetId.IDENTITY, sequence = "1")
    public AssetType getType() { return type; }

    @Title(prepend = "Asset: ")
    @Property(maxLength = 80)
    @PropertyLayout(fieldSetId = LayoutConstants.FieldSetId.IDENTITY, sequence = "2")
    public String getSerialNumber() { return serialNumber; }

    @PropertyLayout(fieldSetId = LayoutConstants.FieldSetId.DETAILS, sequence = "3")
    public AssetStatus getStatus() { return status; }

    @PropertyLayout(fieldSetId = LayoutConstants.FieldSetId.DETAILS, sequence = "4")
    public String getAssignedTo() { return assignedTo; }

    @Action(semantics = SemanticsOf.IDEMPOTENT)
    @ActionLayout(
            fieldSetId = LayoutConstants.FieldSetId.DETAILS,
            position = ActionLayout.Position.PANEL,
            describedAs = "Assigns an available asset to an employee"
    )
    public Asset assignTo(
            @Parameter(maxLength = 100)
            @ParameterLayout(named = "Employee") final String employee) {
        this.assignedTo = employee.trim();
        this.status = AssetStatus.ASSIGNED;
        return this;
    }

    @Action(semantics = SemanticsOf.IDEMPOTENT)
    @ActionLayout(
            fieldSetId = LayoutConstants.FieldSetId.DETAILS,
            position = ActionLayout.Position.PANEL,
            describedAs = "Returns an assigned asset to inventory"
    )
    public Asset returnToInventory() {
        this.assignedTo = null;
        this.status = AssetStatus.AVAILABLE;
        return this;
    }

    @Action(semantics = SemanticsOf.IDEMPOTENT_ARE_YOU_SURE)
    @ActionLayout(
            fieldSetId = LayoutConstants.FieldSetId.DETAILS,
            position = ActionLayout.Position.PANEL,
            describedAs = "Permanently retires an asset"
    )
    public Asset retire() {
        this.assignedTo = null;
        this.status = AssetStatus.RETIRED;
        return this;
    }

    @MemberSupport
    public String disableAssignTo() {
        return status == AssetStatus.AVAILABLE ? null : "Only available assets can be assigned";
    }

    @MemberSupport
    public String validate0AssignTo(final String employee) {
        return employee == null || employee.isBlank() ? "Employee name is required" : null;
    }

    @MemberSupport
    public String disableReturnToInventory() {
        return status == AssetStatus.ASSIGNED ? null : "Only assigned assets can be returned";
    }

    @MemberSupport
    public String disableRetire() {
        if (status == AssetStatus.ASSIGNED) {
            return "Return the asset before retiring it";
        }
        return status == AssetStatus.RETIRED ? "The asset is already retired" : null;
    }

    @Override
    public int compareTo(Asset other) {
        return this.serialNumber.compareTo(other.serialNumber);
    }
}