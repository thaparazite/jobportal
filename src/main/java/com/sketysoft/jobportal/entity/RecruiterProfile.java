package com.sketysoft.jobportal.entity;

import jakarta.persistence.*;

import lombok.*;

@Entity
@Table(name = "recruiter_profile")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class RecruiterProfile {

  @Id
  private int userAccountId;

  @OneToOne
  @JoinColumn(name = "user_account_id")
  @MapsId
  private Users userId;

  private String firstName;
  private String lastName;
  private String city;
  private String state;
  private String country;
  private String company;

  @Column(nullable = false, length = 64)
  private String profilePhoto;

  public RecruiterProfile(Users userId) {
    this.userId = userId;
  }

  /**
   * @return the path to the profile photo of the recruiter.
   */
  @Transient
  public String getPhotosImagePath() {
    if (profilePhoto == null) return null;
    return "/photos/recruiter/" + userAccountId + "/" + profilePhoto;
  }

  @Override
  public String toString() {
    return """
    RecruiterProfile{
      userAccountId=%d,
      userId=%s,
      firstName='%s',
      lastName='%s',
      city='%s',
      state='%s',
      country='%s',
      company='%s',
      profilePhoto='%s'
    }""".formatted(userAccountId, userId, firstName, lastName, city, state, country, company, profilePhoto);
  }

}// end of RecruiterProfile class
