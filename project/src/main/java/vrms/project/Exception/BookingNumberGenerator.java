package vrms.project.Exception;


import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class BookingNumberGenerator {

    private final AtomicInteger counter = new AtomicInteger(1);

    public String generate() {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        int seq = counter.getAndIncrement() % 10000;
        return String.format("BK-%s-%04d", date, seq);
    }
}