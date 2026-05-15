package com.secondhand.swap.controller;

import com.secondhand.swap.dto.Result;
import com.secondhand.swap.dto.StatisticsVO;
import com.secondhand.swap.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/statistics")
@CrossOrigin(origins = "http://localhost:3007")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    @GetMapping("/overall")
    public Result<StatisticsVO> getOverallStatistics() {
        return Result.success(statisticsService.getOverallStatistics());
    }

    @GetMapping("/date")
    public Result<StatisticsVO> getStatisticsByDate(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endDate) {
        return Result.success(statisticsService.getStatisticsByDate(startDate, endDate));
    }

    @GetMapping("/department")
    public Result<StatisticsVO> getStatisticsByDepartment(@RequestParam(required = false) String department) {
        return Result.success(statisticsService.getStatisticsByDepartment(department));
    }
}
