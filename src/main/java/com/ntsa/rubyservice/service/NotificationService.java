package com.ntsa.rubyservice.service;

import com.ntsa.rubyservice.web.dto.UpdateOrderStatusDto;
import com.ntsa.rubyservice.web.dto.UpdateOrderStatusResponseDto;

public interface NotificationService {
    UpdateOrderStatusResponseDto processUpdateOrderStatus(UpdateOrderStatusDto requestData);
}
