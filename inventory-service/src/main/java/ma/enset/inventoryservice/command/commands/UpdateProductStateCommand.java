package ma.enset.inventoryservice.command.commands;

import ma.enset.inventoryservice.enums.ProductState;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Getter @AllArgsConstructor @NoArgsConstructor
public class UpdateProductStateCommand {
    @TargetAggregateIdentifier
    private String id;
    private ProductState state;
}
