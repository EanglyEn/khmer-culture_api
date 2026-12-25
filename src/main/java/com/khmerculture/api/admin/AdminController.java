package com.khmerculture.api.admin;

import com.khmerculture.api.item.service.ItemService;
import com.khmerculture.api.record.service.RecordService;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(AdminKeyInterceptor.ADMIN_PATH)
public class AdminController {

    private final ItemService itemService;
    private final RecordService recordService;

    public AdminController(ItemService itemService, RecordService recordService) {
        this.itemService = itemService;
        this.recordService = recordService;
    }

    @GetMapping("/session")
    public Map<String, String> session() {
        return Map.of("status", "ok");
    }

    @GetMapping("/summary")
    public AdminSummary summary() {
        return new AdminSummary(
                itemService.count(),
                recordService.count(),
                itemService.categories(),
                recordService.categoryCounts());
    }
}
