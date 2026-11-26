package club.itstudio.manager.service;

import club.itstudio.manager.entity.Consumable;
import club.itstudio.manager.entity.ConsumableRecord;
import club.itstudio.manager.entity.User;
import club.itstudio.manager.repository.ConsumableRecordRepository;
import club.itstudio.manager.repository.ConsumableRepository;
import club.itstudio.manager.repository.DepartmentRepository;
import club.itstudio.manager.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConsumableLifecycleTest {
    @Mock ConsumableRepository consumables;
    @Mock ConsumableRecordRepository records;
    @Mock UserRepository users;
    @Mock DepartmentRepository departments;
    @InjectMocks ConsumableService service;

    @Test void consumableModeConsumesTotalStockAndCannotBeReturned() {
        Consumable item = item("CONSUMABLE", 10, 10); User user = user(1L);
        when(consumables.findByIdForUpdate(1L)).thenReturn(Optional.of(item));
        when(users.findById(1L)).thenReturn(Optional.of(user));
        when(records.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        ConsumableRecord record = service.borrowConsumable(1L, 1L, null, 3, "领用");
        assertThat(item.getTotalQuantity()).isEqualTo(7);
        assertThat(item.getAvailableQuantity()).isEqualTo(7);
        assertThat(record.getStatus()).isEqualTo("CONSUMED");
        assertThatThrownBy(() -> service.returnConsumable(1L, 0, user, false)).isInstanceOf(RuntimeException.class);
    }

    @Test void returnableModeSupportsPartialReturnWithoutOverReturning() {
        Consumable item = item("RETURNABLE", 10, 5); User user = user(1L);
        ConsumableRecord record = new ConsumableRecord(); record.setId(2L); record.setConsumable(item); record.setUser(user); record.setQuantity(4); record.setReturnedQuantity(0); record.setStatus("BORROWED");
        when(records.findById(2L)).thenReturn(Optional.of(record));
        when(consumables.findByIdForUpdate(1L)).thenReturn(Optional.of(item));
        when(consumables.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(records.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        service.returnConsumable(2L, 2, user, false);
        assertThat(item.getAvailableQuantity()).isEqualTo(7);
        assertThat(record.getStatus()).isEqualTo("PARTIAL_RETURN");
        assertThat(record.getReturnedQuantity()).isEqualTo(2);
        assertThatThrownBy(() -> service.returnConsumable(2L, 3, user, false)).isInstanceOf(IllegalArgumentException.class);
    }

    private Consumable item(String mode, int total, int available) { Consumable item = new Consumable(); item.setId(1L); item.setInventoryMode(mode); item.setTotalQuantity(total); item.setAvailableQuantity(available); return item; }
    private User user(long id) { User user = new User(); user.setId(id); user.setActive(true); return user; }
}
