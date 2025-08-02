package com.sketysoft.jobportal.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.validator.constraints.Length;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class JobPostActivity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer jobPostId;

  @ManyToOne
  @JoinColumn(name = "postedById", referencedColumnName = "userId")
  private Users postedById;

  @ManyToOne(cascade = CascadeType.ALL)
  @JoinColumn(name = "jobLocationId", referencedColumnName = "Id")
  private JobLocation jobLocationId;

  @ManyToOne(cascade = CascadeType.ALL)
  @JoinColumn(name = "jobCompanyId", referencedColumnName = "Id")
  private JobCompany jobCompanyId;

  @Transient
  private Boolean isActive;

  @Transient
  private Boolean isSaved;

  @Length(max = 10000)
  private String descriptionOfJob;

  private String jobType;
  private String salary;
  private String remote;

  @DateTimeFormat(pattern = "dd-MM-yyyy")
  private Date postedDate;
  private String jobTitle;

  @Override
  public String toString() {
    return """
    JobPostActivity{
      jobPostId=%d,
      postedById=%s,
      jobLocationId=%s,
      jobCompanyId=%s,
      isActive=%s,
      isSaved=%s,
      descriptionOfJob='%s',
      jobType='%s',
      salary='%s',
      remote='%s',
      postedDate=%s,
      jobTitle='%s'
    }""".formatted(jobPostId, postedById, jobLocationId, jobCompanyId, isActive, isSaved, descriptionOfJob, jobType, salary, remote, postedDate, jobTitle);
  }// end of toString method

}// end of JobPostActivity
