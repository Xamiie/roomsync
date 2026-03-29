package com.roomsync.matching.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "user_preferences")
@Getter
@Setter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class PreferenceProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "user_id", nullable = false, unique = true)
    private UUID userId;

    @Column(name = "budget_min", nullable = false)
    private Long budgetMin;

    @Column(name = "budget_max", nullable = false)
    private Long budgetMax;

    @Enumerated(EnumType.STRING)
    @Column(name = "preferred_gender")
    @Builder.Default
    private PreferredGender preferredGender = PreferredGender.PREFER_NOT_TO_SAY;

    @Enumerated(EnumType.STRING)
    @Column(name = "cleanliness", nullable = false)
    private Cleanliness cleanliness;

    @Enumerated(EnumType.STRING)
    @Column(name = "sleep_schedule", nullable = false)
    private SleepSchedule sleepSchedule;

    @Enumerated(EnumType.STRING)
    @Column(name = "social_habit", nullable = false)
    private SocialLevel socialHabit;

    @Enumerated(EnumType.STRING)
    @Column(name = "pet_tolerance", nullable = false)
    private PetTolerance petTolerance;

    @Enumerated(EnumType.STRING)
    @Column(name = "smoking_tolerance", nullable = false)
    private SmokingTolerance smokingTolerance;

    @Enumerated(EnumType.STRING)
    @Column(name = "visitor_tolerance", nullable = false)
    private VisitorTolerance visitorTolerance;

    @Column(name = "min_preferred_age")
    private Integer minPreferredAge;

    @Column(name = "max_preferred_age")
    private Integer maxPreferredAge;

    @Column(name = "preferred_state", length = 100)
    private String preferredState;

    @Column(name = "preferred_city", length = 100)
    private String preferredCity;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;
}
