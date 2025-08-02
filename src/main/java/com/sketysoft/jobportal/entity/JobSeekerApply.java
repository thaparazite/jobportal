package com.sketysoft.jobportal.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Entity
@Table(uniqueConstraints = {
@UniqueConstraint(columnNames = {"userId", "job"})
})
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class JobSeekerApply {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  @ManyToOne(cascade = CascadeType.ALL)
  @JoinColumn(name = "userId", referencedColumnName = "user_account_id")
  private JobSeekerProfile userId;

  @ManyToOne
  @JoinColumn(name = "job", referencedColumnName = "jobPostId")
  private JobPostActivity job;

  @DateTimeFormat(pattern = "dd-MM-yyyy")
  private Date applyDate;

  private String coverLetter;

  @Override
  public String toString() {
    return """
    JobSeekerApply{
      id=%d,
      jobSeekerProfile=%s,
      job=%s,
      applyDate=%s,
      coverLetter='%s'
    }""".formatted(id, userId, job, applyDate, coverLetter);
  }

}// end of JobSeekerApply class
