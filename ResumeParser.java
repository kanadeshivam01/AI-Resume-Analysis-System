package com.example.resumescreening.utils;

import org.apache.tika.Tika;
import org.springframework.web.multipart.MultipartFile;

public class ResumeParser {

    public static String extractText(MultipartFile file) {

        try {

            Tika tika = new Tika();

            String text = tika.parseToString(file.getInputStream());

            return text;

        } catch (Exception e) {

            e.printStackTrace();
            return "";
        }
    }

}