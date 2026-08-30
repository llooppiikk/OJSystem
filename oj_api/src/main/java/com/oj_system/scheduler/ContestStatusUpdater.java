package com.oj_system.scheduler;

import com.oj_system.pojo.entity.Contest;
import com.oj_system.pojo.enums.ContestStatus;
import com.oj_system.service.ContestService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
@Slf4j
public class ContestStatusUpdater {

    @Autowired
    private ContestService contestService;

    /**
     * 每分钟检查一次比赛状态
     */
    @Scheduled(cron = "0 * * * * ?")
    public void updateContestStatus() {
        Instant now = Instant.now();
        List<Contest> contests = contestService.getActiveOrUpcomingContests();
        for (Contest contest : contests) {
            Instant startTime = contest.getStartTime();
            Instant contestEnd = contest.getEndTime();
            if (contestEnd == null) {
                contestEnd = startTime.plus(contest.getDuration(), ChronoUnit.MINUTES);
            }
            if (contestEnd.isBefore(now) && contest.getStatus() != ContestStatus.ENDED.getCode()) {
                contestService.updateContestStatus(contest.getId(), ContestStatus.ENDED.getCode());
            }
            if (startTime.isBefore(now) && contest.getStatus() != ContestStatus.ACTIVE.getCode()) {
                contestService.updateContestStatus(contest.getId(), ContestStatus.ACTIVE.getCode());
            }
        }
    }
}
