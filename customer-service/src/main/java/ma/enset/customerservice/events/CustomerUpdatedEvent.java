package ma.enset.customerservice.events;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter @AllArgsConstructor @NoArgsConstructor
public class CustomerUpdatedEvent {
    private String id;
    private String name;
    private String address;
    private String email;
    private String phone;
}
