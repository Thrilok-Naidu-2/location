package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;

import java.time.Instant;

public interface DataIntegrityProcessor {

    DataIntegrityResult getDataintegrityResultforClfmas(final I0882Message message, final I0882Message.MdInterface mdInterface, final Instant startTime, final Instant endTime);

    DataIntegrityResult getDataintegrityResultforClsmas(final I0882Message message, final I0882Message.MdInterface mdInterface, final Instant startTime, final Instant endTime);
}
