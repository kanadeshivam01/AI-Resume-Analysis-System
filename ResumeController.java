package com.example.resumescreening.controller;

import com.example.resumescreening.model.Candidate;
import com.example.resumescreening.repository.CandidateRepository;
import com.example.resumescreening.service.ResumeService;
import com.example.resumescreening.utils.ResumeParser;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;

@RestController
public class ResumeController {

    @Autowired
    private ResumeService resumeService;

    @Autowired
    private CandidateRepository candidateRepository;

    private String formatSkills(List<String> list, String type) {
        StringBuilder html = new StringBuilder();
        for (String item : list) {
            html.append("<span class='skill-tag skill-").append(type).append("'>").append(item).append("</span>");
        }
        return html.toString();
    }

    private String formatRecommendations(List<String> list) {
        StringBuilder html = new StringBuilder();
        int i = 1;
        for (String item : list) {
            html.append(
                    "<div class='rec-item'>" +
                            "<span class='rec-num'>" + i++ + "</span>" +
                            "<span class='rec-text'>" + item + "</span>" +
                            "<span class='rec-arrow'>→</span>" +
                            "</div>"
            );
        }
        return html.toString();
    }

    @PostMapping("/upload")
    public String uploadResume(
            @RequestParam("file") MultipartFile file,
            @RequestParam("jobDescription") String jobDescription) {

        try {
            String text = ResumeParser.extractText(file);
            List<String> skills = resumeService.extractSkills(text);
            List<String> requiredSkills = Arrays.stream(jobDescription.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .toList();

            int score = resumeService.calculateScore(skills, requiredSkills);
            List<String> missingSkills = resumeService.findSkillGap(skills, requiredSkills);
            List<String> recommendations = resumeService.recommendLearning(missingSkills);

            Candidate candidate = new Candidate();
            candidate.setName(file.getOriginalFilename());
            candidate.setEmail("unknown");
            candidate.setSkills(skills.toString());
            candidate.setScore(score);
            candidateRepository.save(candidate);

            String tierClass  = score >= 70 ? "tier-high" : score >= 40 ? "tier-mid" : "tier-low";
            String tierLabel  = score >= 70 ? "Strong Match" : score >= 40 ? "Partial Match" : "Low Match";
            String scoreColor = score >= 70 ? "#06d6a0" : score >= 40 ? "#fbbf24" : "#f72585";

            String fileName = file.getOriginalFilename();

            return "<!DOCTYPE html>" +
                    "<html lang='en'><head>" +
                    "<meta charset='UTF-8'>" +
                    "<meta name='viewport' content='width=device-width, initial-scale=1.0'>" +
                    "<title>Resume Insights · " + fileName + "</title>" +
                    "<link rel='preconnect' href='https://fonts.googleapis.com'>" +
                    "<link href='https://fonts.googleapis.com/css2?family=Syne:wght@400;700;800&family=DM+Sans:wght@300;400;500&display=swap' rel='stylesheet'>" +
                    "<style>" +
                    "*,*::before,*::after{box-sizing:border-box;margin:0;padding:0;}" +
                    ":root{" +
                    "  --bg:#080c14;--surface:#0f1521;--card:#131c2e;" +
                    "  --border:rgba(99,179,255,0.12);--accent:#3b82f6;" +
                    "  --accent2:#06d6a0;--text:#e2eaf7;--muted:#6b7fa3;" +
                    "}" +
                    "html,body{min-height:100%;background:var(--bg);color:var(--text);font-family:'DM Sans',sans-serif;}" +
                    "body::before{content:'';position:fixed;inset:0;" +
                    "  background-image:linear-gradient(rgba(59,130,246,0.04) 1px,transparent 1px)," +
                    "    linear-gradient(90deg,rgba(59,130,246,0.04) 1px,transparent 1px);" +
                    "  background-size:48px 48px;pointer-events:none;z-index:0;}" +
                    ".blob{position:fixed;border-radius:50%;filter:blur(120px);pointer-events:none;z-index:0;}" +
                    ".blob1{width:500px;height:500px;background:rgba(59,130,246,0.1);top:-150px;left:-100px;}" +
                    ".blob2{width:400px;height:400px;background:rgba(6,214,160,0.07);bottom:-100px;right:-80px;}" +
                    ".page{position:relative;z-index:1;max-width:780px;margin:0 auto;padding:48px 24px 80px;}" +
                    ".back-link{display:inline-flex;align-items:center;gap:8px;color:var(--muted);font-size:13px;" +
                    "  font-weight:500;text-decoration:none;margin-bottom:40px;transition:color 0.2s,gap 0.2s;}" +
                    ".back-link:hover{color:var(--accent);gap:12px;}" +
                    ".badge-ai{display:inline-flex;align-items:center;gap:7px;background:rgba(59,130,246,0.1);" +
                    "  border:1px solid rgba(59,130,246,0.25);color:var(--accent);font-size:11px;font-weight:500;" +
                    "  letter-spacing:0.12em;text-transform:uppercase;padding:6px 14px;border-radius:100px;margin-bottom:18px;}" +
                    ".dot{width:6px;height:6px;background:var(--accent);border-radius:50%;" +
                    "  animation:pulse 2s ease-in-out infinite;display:inline-block;}" +
                    "@keyframes pulse{0%,100%{opacity:1}50%{opacity:0.4}}" +
                    "h1{font-family:'Syne',sans-serif;font-size:34px;font-weight:800;letter-spacing:-0.02em;" +
                    "  background:linear-gradient(135deg,#e2eaf7 30%,#3b82f6 100%);" +
                    "  -webkit-background-clip:text;-webkit-text-fill-color:transparent;background-clip:text;" +
                    "  margin-bottom:6px;}" +
                    ".filename{font-size:13px;color:var(--muted);margin-bottom:36px;word-break:break-all;}" +
                    ".filename span{color:var(--accent2);font-weight:500;}" +

                    /* score hero */
                    ".score-hero{background:var(--card);border:1px solid var(--border);border-radius:20px;" +
                    "  padding:32px;margin-bottom:24px;display:flex;align-items:center;gap:32px;" +
                    "  animation:fadeIn 0.5s ease both;}" +
                    ".score-ring{position:relative;width:110px;height:110px;flex-shrink:0;}" +
                    ".score-ring svg{transform:rotate(-90deg);}" +
                    ".ring-bg{fill:none;stroke:rgba(255,255,255,0.06);stroke-width:8;}" +
                    ".ring-fill{fill:none;stroke-width:8;stroke-linecap:round;" +
                    "  stroke-dasharray:283;stroke-dashoffset:" + (int)(283 - 2.83 * score) + ";" +
                    "  stroke:" + scoreColor + ";transition:stroke-dashoffset 1.2s cubic-bezier(.22,.68,0,1.2);}" +
                    ".ring-label{position:absolute;inset:0;display:flex;flex-direction:column;align-items:center;" +
                    "  justify-content:center;}" +
                    ".ring-pct{font-family:'Syne',sans-serif;font-weight:800;font-size:22px;color:" + scoreColor + ";}" +
                    ".ring-sub{font-size:10px;color:var(--muted);letter-spacing:0.06em;text-transform:uppercase;}" +
                    ".score-info{flex:1;}" +
                    ".score-info h2{font-family:'Syne',sans-serif;font-size:22px;font-weight:800;margin-bottom:8px;}" +
                    ".tier-pill{display:inline-block;font-size:11px;font-weight:600;letter-spacing:0.08em;" +
                    "  text-transform:uppercase;padding:4px 12px;border-radius:100px;margin-bottom:12px;" +
                    "  background:rgba(59,130,246,0.1);border:1px solid rgba(59,130,246,0.25);color:var(--accent);}" +
                    ".tier-high .tier-pill{background:rgba(6,214,160,0.1);border-color:rgba(6,214,160,0.3);color:#06d6a0;}" +
                    ".tier-mid  .tier-pill{background:rgba(251,191,36,0.1);border-color:rgba(251,191,36,0.3);color:#fbbf24;}" +
                    ".tier-low  .tier-pill{background:rgba(247,37,133,0.1);border-color:rgba(247,37,133,0.3);color:#f72585;}" +
                    ".score-bar-track{height:6px;background:rgba(255,255,255,0.06);border-radius:100px;overflow:hidden;margin-top:4px;}" +
                    ".score-bar-fill{height:100%;border-radius:100px;background:" + scoreColor + ";width:" + score + "%;}" +
                    ".score-desc{font-size:13px;color:var(--muted);margin-top:10px;}" +

                    /* section cards */
                    ".section{background:var(--card);border:1px solid var(--border);border-radius:20px;" +
                    "  padding:28px 28px;margin-bottom:20px;animation:fadeIn 0.6s ease both;}" +
                    ".section-header{display:flex;align-items:center;gap:10px;margin-bottom:20px;}" +
                    ".section-icon{font-size:18px;}" +
                    ".section-title{font-family:'Syne',sans-serif;font-size:15px;font-weight:700;color:var(--text);}" +
                    ".section-count{margin-left:auto;font-size:11px;font-weight:500;color:var(--muted);" +
                    "  background:rgba(255,255,255,0.05);border:1px solid var(--border);" +
                    "  padding:3px 10px;border-radius:100px;}" +

                    /* skill tags */
                    ".skills-wrap{display:flex;flex-wrap:wrap;gap:8px;}" +
                    ".skill-tag{font-size:12px;font-weight:500;padding:6px 14px;border-radius:100px;white-space:nowrap;}" +
                    ".skill-success{background:rgba(6,214,160,0.1);border:1px solid rgba(6,214,160,0.25);color:#06d6a0;}" +
                    ".skill-danger{background:rgba(247,37,133,0.1);border:1px solid rgba(247,37,133,0.25);color:#f87171;}" +
                    ".empty-state{font-size:13px;color:var(--muted);font-style:italic;}" +

                    /* recommendations */
                    ".rec-item{display:flex;align-items:center;gap:14px;padding:14px 16px;border-radius:12px;" +
                    "  background:rgba(255,255,255,0.025);border:1px solid var(--border);margin-bottom:10px;" +
                    "  transition:background 0.2s,border-color 0.2s;}" +
                    ".rec-item:hover{background:rgba(59,130,246,0.06);border-color:rgba(59,130,246,0.2);}" +
                    ".rec-num{width:26px;height:26px;border-radius:8px;background:rgba(59,130,246,0.15);" +
                    "  border:1px solid rgba(59,130,246,0.25);color:var(--accent);font-family:'Syne',sans-serif;" +
                    "  font-size:12px;font-weight:700;display:flex;align-items:center;justify-content:center;flex-shrink:0;}" +
                    ".rec-text{flex:1;font-size:13px;color:var(--text);}" +
                    ".rec-arrow{color:var(--muted);font-size:16px;}" +

                    /* back button */
                    ".btn-back{display:inline-flex;align-items:center;gap:8px;margin-top:8px;" +
                    "  background:var(--accent);color:white;font-family:'Syne',sans-serif;font-weight:700;" +
                    "  font-size:14px;letter-spacing:0.03em;padding:14px 28px;border-radius:14px;" +
                    "  text-decoration:none;transition:transform 0.2s,box-shadow 0.2s;" +
                    "  box-shadow:0 4px 20px rgba(59,130,246,0.3);}" +
                    ".btn-back:hover{transform:translateY(-2px);box-shadow:0 8px 28px rgba(59,130,246,0.45);}" +
                    ".btn-rankings{display:inline-flex;align-items:center;gap:8px;margin-top:8px;margin-left:12px;" +
                    "  background:transparent;color:var(--accent2);font-family:'Syne',sans-serif;font-weight:700;" +
                    "  font-size:14px;letter-spacing:0.03em;padding:13px 28px;border-radius:14px;" +
                    "  text-decoration:none;border:1.5px solid rgba(6,214,160,0.3);" +
                    "  transition:transform 0.2s,background 0.2s,box-shadow 0.2s;}" +
                    ".btn-rankings:hover{transform:translateY(-2px);background:rgba(6,214,160,0.07);" +
                    "  box-shadow:0 6px 20px rgba(6,214,160,0.15);border-color:var(--accent2);}" +
                    ".actions{margin-top:8px;}" +

                    "@keyframes fadeIn{from{opacity:0;transform:translateY(16px)}to{opacity:1;transform:translateY(0)}}" +
                    "</style></head><body>" +

                    "<div class='blob blob1'></div>" +
                    "<div class='blob blob2'></div>" +

                    "<div class='page'>" +

                    "<a href='/' class='back-link'>← Back to Upload</a>" +

                    "<div class='badge-ai'><span class='dot'></span> Analysis Complete</div>" +
                    "<h1>Resume Insights</h1>" +
                    "<p class='filename'>📄 <span>" + fileName + "</span></p>" +

                    // Score hero
                    "<div class='score-hero " + tierClass + "'>" +
                    "  <div class='score-ring'>" +
                    "    <svg width='110' height='110' viewBox='0 0 110 110'>" +
                    "      <circle class='ring-bg' cx='55' cy='55' r='45'/>" +
                    "      <circle class='ring-fill' cx='55' cy='55' r='45'/>" +
                    "    </svg>" +
                    "    <div class='ring-label'>" +
                    "      <span class='ring-pct'>" + score + "%</span>" +
                    "      <span class='ring-sub'>match</span>" +
                    "    </div>" +
                    "  </div>" +
                    "  <div class='score-info'>" +
                    "    <h2>Skill Match Score</h2>" +
                    "    <span class='tier-pill'>" + tierLabel + "</span>" +
                    "    <div class='score-bar-track'><div class='score-bar-fill'></div></div>" +
                    "    <p class='score-desc'>Matched " + (requiredSkills.size() - missingSkills.size()) + " of " + requiredSkills.size() + " required skills.</p>" +
                    "  </div>" +
                    "</div>" +

                    // Detected skills
                    "<div class='section'>" +
                    "  <div class='section-header'>" +
                    "    <span class='section-icon'>✅</span>" +
                    "    <span class='section-title'>Detected Skills</span>" +
                    "    <span class='section-count'>" + skills.size() + " found</span>" +
                    "  </div>" +
                    "  <div class='skills-wrap'>" +
                    (skills.isEmpty() ? "<span class='empty-state'>No matching skills detected.</span>" : formatSkills(skills, "success")) +
                    "  </div>" +
                    "</div>" +

                    // Missing skills
                    "<div class='section'>" +
                    "  <div class='section-header'>" +
                    "    <span class='section-icon'>⚠️</span>" +
                    "    <span class='section-title'>Skill Gaps</span>" +
                    "    <span class='section-count'>" + missingSkills.size() + " missing</span>" +
                    "  </div>" +
                    "  <div class='skills-wrap'>" +
                    (missingSkills.isEmpty() ? "<span class='empty-state'>🎉 No skill gaps — all required skills matched!</span>" : formatSkills(missingSkills, "danger")) +
                    "  </div>" +
                    "</div>" +

                    // Recommendations
                    "<div class='section'>" +
                    "  <div class='section-header'>" +
                    "    <span class='section-icon'>📚</span>" +
                    "    <span class='section-title'>Recommended Learning</span>" +
                    "    <span class='section-count'>" + recommendations.size() + " resources</span>" +
                    "  </div>" +
                    (recommendations.isEmpty() ? "<span class='empty-state'>No recommendations needed — great skill coverage!</span>" : formatRecommendations(recommendations)) +
                    "</div>" +

                    // Actions
                    "<div class='actions'>" +
                    "  <a href='/' class='btn-back'>← Analyse Another</a>" +
                    "  <a href='/candidates.html' class='btn-rankings'>📊 View Rankings</a>" +
                    "</div>" +

                    "</div>" + // .page
                    "</body></html>";

        } catch (Exception e) {
            e.printStackTrace();
            return "<html><body style='background:#080c14;color:#e2eaf7;font-family:sans-serif;" +
                    "display:flex;align-items:center;justify-content:center;height:100vh;'>" +
                    "<div style='text-align:center'><p style='font-size:48px'>⚠️</p>" +
                    "<p style='margin-top:16px;color:#6b7fa3'>Error processing resume. Please try again.</p>" +
                    "<a href='/' style='display:inline-block;margin-top:24px;color:#3b82f6;'>← Go back</a>" +
                    "</div></body></html>";
        }
    }

    @GetMapping("/candidates")
    public List<Candidate> getCandidates() {
        return candidateRepository.findAllByOrderByScoreDesc();
    }
}
