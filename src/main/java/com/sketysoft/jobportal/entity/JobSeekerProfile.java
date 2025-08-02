package com.sketysoft.jobportal.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Table(name = "job_seeker_profile")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class JobSeekerProfile {

  @Id
  private Integer userAccountId;

  @OneToOne
  @JoinColumn(name = "user_account_id")
  @MapsId
  private Users userId;

  @NonNull
  private String firstName;
  private String lastName;
  private String city;
  private String state;
  private String country;
  private String workAuthorization;
  private String employmentType;
  private String resume;

  @Column(nullable = true, length = 64)
  private String profilePhoto;

  @OneToMany(targetEntity = Skills.class, mappedBy = "jobSeekerProfile", cascade = CascadeType.ALL)
  private List<Skills> skills;

  public JobSeekerProfile(Users userId) {
    this.userId = userId;
  }

  /**
   * Returns the path to the profile photo.
   * If the profile photo is null, it returns null.
   *
   * @return the path to the profile photo or null if not set
   */
  @Transient
  public String getPhotosImagePath() {
    if (profilePhoto == null || userAccountId == null) return null;
    return "/photos/jobseeker/" + userAccountId + "/" + profilePhoto;
  }

  @Override
  public String toString() {
    return """
    JobSeekerProfile{
      userAccountId=%d,
      userId=%s,
      firstName='%s',
      lastName='%s',
      city='%s',
      state='%s',
      country='%s',
      workAuthorization='%s',
      employmentType='%s',
      resume='%s',
      profilePhoto='%s'
    }""".formatted(userAccountId, userId, firstName, lastName, city, state, country, workAuthorization, employmentType, resume, profilePhoto);
  }

}// end of JobSeekerProfile class
