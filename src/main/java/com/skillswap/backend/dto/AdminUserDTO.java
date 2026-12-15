package com.skillswap.backend.dto;

public class AdminUserDTO {

    private Long id;
    private String name;
    private String email;
    private String aboutMe;
    private String teachSkills;
    private String learnSkills;
    private String experienceLevel;
    private boolean online;

    public AdminUserDTO(Long id, String name, String email,
                        String aboutMe, String teachSkills,
                        String learnSkills, String experienceLevel,
                        boolean online) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.aboutMe = aboutMe;
        this.teachSkills = teachSkills;
        this.learnSkills = learnSkills;
        this.experienceLevel = experienceLevel;
        this.online = online;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getAboutMe() { return aboutMe; }
    public String getTeachSkills() { return teachSkills; }
    public String getLearnSkills() { return learnSkills; }
    public String getExperienceLevel() { return experienceLevel; }
    public boolean isOnline() { return online; }
}