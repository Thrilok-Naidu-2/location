package com.marksandspencer.extractor.logging;

import ch.qos.logback.classic.pattern.ClassicConverter;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.springframework.stereotype.Component;


/**
 * Converter for user name value in log messages.
 */
@Component
public class ExtractorLoggerConverter extends ClassicConverter {

    //@Resource
    //private UserHelper userHelper;
    private static String stuff;

    public ExtractorLoggerConverter() {
        //this.userHelper = new UserHelper();
    }

    //@Autowired
    //public UserConverter(final UserHelper userHelper) {
      //  this.userHelper = userHelper;
    //}

    public void setStuff(final String str) {
        stuff = str;
    }

    @Override
    public String convert(final ILoggingEvent event) {
        //final RDAUserDetails user = userHelper.retrieveSessionUserDetails();
        //if (user != null) {
          //  return user.getUsername();
        //}
        return stuff;
    }

}