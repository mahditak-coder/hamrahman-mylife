package com.hamrahman.mylife.domain.usecase;

import com.hamrahman.mylife.core.QuickCaptureParser;
import com.hamrahman.mylife.data.repository.LifeRepository;

/** Domain: ثبت سریع — پیشنهاد قابل ویرایش، سپس ذخیره. */
public class CaptureUseCase {
    private final LifeRepository repo;
    public CaptureUseCase(LifeRepository repo) { this.repo = repo; }

    public QuickCaptureParser.Result preview(String text) {
        return QuickCaptureParser.parse(text, System.currentTimeMillis());
    }

    public long save(QuickCaptureParser.Result preview, String title,
                     long dueAt, int reminderMinutes) {
        return repo.saveCapture(preview, title, dueAt, reminderMinutes);
    }
}
