package com.example.resumescreening.service;

import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ResumeService {

    List<String> skillDatabase = Arrays.asList(
            "Java",
            "Spring Boot",
            "Python",
            "SQL",
            "HTML",
            "CSS",
            "JavaScript",
            "Machine Learning",
            "React",
            "Docker"
    );

    public List<String> extractSkills(String resumeText){

        List<String> foundSkills = new ArrayList<>();

        for(String skill : skillDatabase){

            if(resumeText.toLowerCase().contains(skill.toLowerCase())){
                foundSkills.add(skill);
            }

        }

        return foundSkills;
    }

//    public int calculateScore(List<String> foundSkills, List<String> requiredSkills){
//
//        int matched = 0;
//
//        for(String skill : requiredSkills){
//
//            if(foundSkills.contains(skill)){
//                matched++;
//            }
//
//        }
//
//        return (matched * 100) / requiredSkills.size();
//    }
//
//    public List<String> findSkillGap(List<String> foundSkills, List<String> requiredSkills){
//
//        List<String> missingSkills = new ArrayList<>();
//
//        for(String skill : requiredSkills){
//
//            if(!foundSkills.contains(skill)){
//                missingSkills.add(skill);
//            }
//
//        }
//
//        return missingSkills;
//    }
public int calculateScore(List<String> foundSkills, List<String> requiredSkills){

    int matched = 0;

    for(String req : requiredSkills){

        for(String found : foundSkills){

            if(found.equalsIgnoreCase(req)){
                matched++;
                break;
            }

        }

    }

    if(requiredSkills.size() == 0) return 0;

    return (matched * 100) / requiredSkills.size();
}
    public List<String> findSkillGap(List<String> foundSkills, List<String> requiredSkills){

        List<String> missing = new ArrayList<>();

        for(String req : requiredSkills){

            boolean found = false;

            for(String skill : foundSkills){

                if(skill.equalsIgnoreCase(req)){
                    found = true;
                    break;
                }

            }

            if(!found){
                missing.add(req);
            }

        }

        return missing;
    }

    public List<String> recommendLearning(List<String> missingSkills){

        List<String> recommendations = new ArrayList<>();

        for(String skill : missingSkills){

            switch(skill){

                case "Spring Boot":
                    recommendations.add("Spring Boot Fundamentals Course");
                    break;

                case "REST API":
                    recommendations.add("REST API Development Guide");
                    break;

                case "Docker":
                    recommendations.add("Docker for Beginners");
                    break;

                default:
                    recommendations.add("Learn " + skill);
            }

        }

        return recommendations;
    }
}