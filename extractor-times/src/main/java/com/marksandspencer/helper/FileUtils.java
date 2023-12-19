package com.marksandspencer.helper;

import com.marksandspencer.extractor.domain.kafka.I005Message;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.io.xml.StaxDriver;
import com.thoughtworks.xstream.security.NoTypePermission;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.net.URL;

/**
 * Note: reused from other apps (almost same, removed unused datetime converter).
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

    public static String readFile(final String fileName) throws IOException {
        final StringBuilder builder = new StringBuilder();
        try (BufferedReader br = new BufferedReader((new FileReader(getFile(fileName))))) {
            String currentLine;
            while ((currentLine = br.readLine()) != null) {
                builder.append(currentLine);
            }
            return builder.toString();
        } catch (FileNotFoundException e) {
            throw new FileNotFoundException(e.toString());
        } catch (IOException e) {
            throw new IOException(e.toString());
        }
    }

    public static Object convertXmlStringToObject(final String xml, final Class<I005Message> className, final boolean isClassAliasNeeded , final String classAliasName) {
        final XStream xStream = new XStream(new StaxDriver());
        xStream.processAnnotations(className);
        xStream.ignoreUnknownElements();
        xStream.addPermission(NoTypePermission.NONE); //forbid everything
		xStream.allowTypes(new Class[]{className});
        if (isClassAliasNeeded) {
            xStream.alias(classAliasName, className);
        }
        return xStream.fromXML(xml);
    }

    //Overloaded method
    public static Object convertXmlStringToObject(final String xml, final Class<I005Message> className) {
        return convertXmlStringToObject(xml, className , false , null);
    }

    public static Object convertXmlFileToObject(final String fileName, final Class<I005Message> className) throws IOException {
        return convertXmlFileToObject(fileName, className , false , null);
    }

    //Overloaded method
    public static Object convertXmlFileToObject(final String fileName, final Class<I005Message> className, final boolean isClassAliasNeeded , final String classAliasName) throws IOException {
        final String xml = readFile(fileName);
        return convertXmlStringToObject(xml, className, isClassAliasNeeded, classAliasName);

    }
}
