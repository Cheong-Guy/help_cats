package com.catcare.service;

import com.catcare.entity.InventoryFlow;
import com.catcare.entity.InventoryItem;
import com.catcare.entity.User;
import com.catcare.mapper.FeedingPointMapper;
import com.catcare.mapper.FeedingRecordMapper;
import com.catcare.mapper.FeedingTaskMapper;
import com.catcare.mapper.InventoryFlowMapper;
import com.catcare.mapper.InventoryItemMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FeedingServiceTest {

    @Mock
    private FeedingPointMapper feedingPointMapper;
    @Mock
    private FeedingTaskMapper feedingTaskMapper;
    @Mock
    private FeedingRecordMapper feedingRecordMapper;
    @Mock
    private InventoryItemMapper inventoryItemMapper;
    @Mock
    private InventoryFlowMapper inventoryFlowMapper;

    @InjectMocks
    private FeedingService feedingService;

    @Test
    void createFlowOutShouldFailWhenInsufficientInventory() {
        InventoryItem item = new InventoryItem();
        item.setId(1L);
        item.setQuantity(new BigDecimal("3.00"));

        User operator = new User();
        operator.setId(9L);

        when(inventoryItemMapper.selectById(1L)).thenReturn(item);

        RuntimeException ex = assertThrows(RuntimeException.class,
            () -> feedingService.createFlow(
                1L,
                InventoryFlow.FlowType.OUT,
                new BigDecimal("5.00"),
                "consume",
                operator
            )
        );

        assertEquals("Insufficient inventory", ex.getMessage());
    }

    @Test
    void createFlowInShouldUpdateInventoryAndInsertFlow() {
        InventoryItem item = new InventoryItem();
        item.setId(1L);
        item.setQuantity(new BigDecimal("3.00"));

        User operator = new User();
        operator.setId(9L);

        when(inventoryItemMapper.selectById(1L)).thenReturn(item);

        InventoryFlow flow = feedingService.createFlow(
            1L,
            InventoryFlow.FlowType.IN,
            new BigDecimal("2.50"),
            "new donation",
            operator
        );

        assertEquals(new BigDecimal("5.50"), item.getQuantity());
        assertEquals(new BigDecimal("3.00"), flow.getBeforeAmount());
        assertEquals(new BigDecimal("5.50"), flow.getAfterAmount());
        assertEquals(operator.getId(), flow.getOperatorId());

        verify(inventoryItemMapper).updateById(item);
        verify(inventoryFlowMapper).insert(any(InventoryFlow.class));
    }
}
