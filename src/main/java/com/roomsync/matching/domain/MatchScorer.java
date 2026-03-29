package com.roomsync.matching.domain;

import com.roomsync.user.Gender;

public class MatchScorer {

    private static final double WEIGHT_BUDGET = 0.25;
    private static final double WEIGHT_SLEEP = 0.20;
    private static final double WEIGHT_CLEANLINESS = 0.15;
    private static final double WEIGHT_SOCIAL = 0.12;
    private static final double WEIGHT_SMOKING = 0.10;
    private static final double WEIGHT_VISITOR = 0.08;
    private static final double WEIGHT_PET = 0.07;
    private static final double WEIGHT_GENDER = 0.03;

    public static double computeScore(PreferenceProfile seeker, Gender seekerGender,
                                      PreferenceProfile candidate, Gender candidateGender) {

        double genderScore = scoreGender(seeker.getPreferredGender(), candidateGender,
                                         candidate.getPreferredGender(), seekerGender);
        if (genderScore == 0.0) {
            return 0.0;
        }

        double budgetScore = scoreBudget(seeker.getBudgetMin(), seeker.getBudgetMax(),
                                         candidate.getBudgetMin(), candidate.getBudgetMax());

        double sleepScore = scoreEnum(seeker.getSleepSchedule().ordinal(), candidate.getSleepSchedule().ordinal(), 5.0);
        double cleanlinessScore = scoreEnum(seeker.getCleanliness().ordinal(), candidate.getCleanliness().ordinal(), 4.0);
        double socialScore = scoreEnum(seeker.getSocialHabit().ordinal(), candidate.getSocialHabit().ordinal(), 4.0);
        double smokingScore = scoreEnum(seeker.getSmokingTolerance().ordinal(), candidate.getSmokingTolerance().ordinal(), 3.0);
        double visitorScore = scoreEnum(seeker.getVisitorTolerance().ordinal(), candidate.getVisitorTolerance().ordinal(), 4.0);
        double petScore = scoreEnum(seeker.getPetTolerance().ordinal(), candidate.getPetTolerance().ordinal(), 2.0);

        double totalScore = (budgetScore * WEIGHT_BUDGET) +
                            (sleepScore * WEIGHT_SLEEP) +
                            (cleanlinessScore * WEIGHT_CLEANLINESS) +
                            (socialScore * WEIGHT_SOCIAL) +
                            (smokingScore * WEIGHT_SMOKING) +
                            (visitorScore * WEIGHT_VISITOR) +
                            (petScore * WEIGHT_PET) +
                            (genderScore * WEIGHT_GENDER);

        return Math.round(totalScore * 10000.0) / 10000.0;
    }

    private static double scoreGender(PreferredGender seekerPref, Gender candidateGender,
                                      PreferredGender candidatePref, Gender seekerGender) {
        if (isGenderCompatible(seekerPref, candidateGender) && isGenderCompatible(candidatePref, seekerGender)) {
            return 1.0;
        }
        return 0.0;
    }

    private static boolean isGenderCompatible(PreferredGender pref, Gender gender) {
        if (pref == PreferredGender.PREFER_NOT_TO_SAY || pref == PreferredGender.UNKNOWN) {
            return true;
        }
        return pref.name().equals(gender.name());
    }

    private static double scoreBudget(long minA, long maxA, long minB, long maxB) {
        long overlapMin = Math.max(minA, minB);
        long overlapMax = Math.min(maxA, maxB);

        if (overlapMin > overlapMax) {
            return 0.0;
        }

        long totalMin = Math.min(minA, minB);
        long totalMax = Math.max(maxA, maxB);

        if (totalMax == totalMin) {
            return 1.0;
        }

        return (double) (overlapMax - overlapMin) / (totalMax - totalMin);
    }

    private static double scoreEnum(int ordinalA, int ordinalB, double maxDistance) {
        double distance = Math.abs(ordinalA - ordinalB);
        return 1.0 - (distance / maxDistance);
    }
}
