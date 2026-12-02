package com.hamrahman.mylife.domain.usecase;

import com.hamrahman.mylife.core.DailyAdvisor;
import com.hamrahman.mylife.data.repository.LifeRepository;

/** Domain: پیشنهاد آفلاین «الان چه کاری انجام بدهم؟». */
public class DailyAdviceUseCase {
    private final LifeRepository repo;
    public DailyAdviceUseCase(LifeRepository repo) { this.repo = repo; }

    public DailyAdvisor.Suggestion get(int energy, int availableMinutes) {
        return repo.advice(energy, availableMinutes);
    }

    public void accept(DailyAdvisor.Suggestion s) {
        if (s == null) return;
        if ("task".equals(s.kind)) repo.completeTask(s.refId);
        else if ("habit".equals(s.kind)) repo.completeHabit(s.refId);
    }
}
