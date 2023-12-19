package com.marksandspencer.helper;

import com.marksandspencer.extractor.domain.kafka.SiteCdf;
import com.marksandspencer.helper.date.LocalDateConverter;
import com.marksandspencer.helper.date.LocalDateTimeConverter;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.io.xml.StaxDriver;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.net.URL;

/**
 * Created by b8966378 on 28/03/2017.
 */
public class FileUtils {

    FileUtils() {
    }

    public static File getFile(final String fileName) throws FileNotFoundException {
        final URL resource = FileUtils.class.getClassLoader().getResource(fileName);
        if (resource == null) {
            throw  new FileNotFoundException("File \"" + fileName + "\" not found");
        }
        return new File(resource.getFile());
    }

    public static String readFile(final String fileName) throws FileNotFoundException {
        final StringBuilder builder = new StringBuilder();
        try (BufferedReader br = new BufferedReader((new FileReader(getFile(fileName))))) {
            String currentLine;
            while ((currentLine = br.readLine()) != null) {
                builder.append(currentLine);
            }
            return builder.toString();
        } catch (IOException e) {
            throw new FileNotFoundException(e.toString());
        }
    }

    public static Object convertXmlStringToObject(final String xml, final Class<SiteCdf> className, final boolean isClassAliasNeeded , final String classAliasName) {
        final XStream xStream = new XStream(new StaxDriver());
        xStream.processAnnotations(className);
        xStream.ignoreUnknownElements();
        xStream.allowTypes(new Class[]{className});
        if (isClassAliasNeeded) {
            xStream.alias(classAliasName, className);
        }
        final LocalDateConverter dateConverter = new LocalDateConverter();
        xStream.registerConverter(dateConverter);
        final LocalDateTimeConverter dateTimeConverter = new LocalDateTimeConverter();
        xStream.registerConverter(dateTimeConverter);
        return xStream.fromXML(xml);
    }

    //Overloaded method
    public static Object convertXmlStringToObject(final String xml, final Class<SiteCdf> className) {
        return convertXmlStringToObject(xml, className , false , null);
    }

    public static Object convertXmlFileToObject(final String fileName, final Class<SiteCdf> className) throws FileNotFoundException {
        return convertXmlFileToObject(fileName, className , false , null);
    }

    //Overloaded method
    public static Object convertXmlFileToObject(final String fileName, final Class<SiteCdf> className, final boolean isClassAliasNeeded , final String classAliasName) throws FileNotFoundException {
        final String xml = readFile(fileName);
        return convertXmlStringToObject(xml, className, isClassAliasNeeded, classAliasName);

    }
}
