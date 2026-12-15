package com.skillswap.backend.controller;

import com.skillswap.backend.User;
import com.skillswap.backend.repository.UserRepository;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/matches")
@CrossOrigin(origins = "*")
public class MatchController {

    private final UserRepository userRepository;

    public MatchController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<String> findMatches() {

        List<User> users = userRepository.findAll();
        List<String> matches = new ArrayList<>();

        for (User user1 : users) {

            for (User user2 : users) {


                if (user1.getId() < user2.getId()) {
                    if (user1.getTeachSkills() != null &&
                            user2.getLearnSkills() != null &&
                            user1.getTeachSkills().equalsIgnoreCase(user2.getLearnSkills())) {

                        if (user2.getTeachSkills() != null &&
                                user1.getLearnSkills() != null &&
                                user2.getTeachSkills().equalsIgnoreCase(user1.getLearnSkills())) {

                            matches.add(
                                    user1.getName() + " matches with " + user2.getName()
                            );
                        }
                    }
                }
            }
        }

        return matches;
    }
}