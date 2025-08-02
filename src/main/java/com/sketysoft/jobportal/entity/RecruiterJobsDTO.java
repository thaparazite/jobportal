package com.sketysoft.jobportal.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class RecruiterJobsDTO {

  private Long totalCandidates;
  private Integer jobPostId;
  private String jobTitle;
  private JobLocation jobLocationId;
  private JobCompany jobCompanyId;

}// end of RecruiterJobsDTO class
