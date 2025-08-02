package com.sketysoft.jobportal.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Entity
@Table(uniqueConstraints = {
@UniqueConstraint(columnNames = {"userId", "job"})
})
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class JobSeekerSave implements Serializable {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  @ManyToOne(cascade = CascadeType.ALL)
  @JoinColumn(name = "userId", referencedColumnName = "user_account_id")
  private JobSeekerProfile userId;

  @ManyToOne(cascade = CascadeType.ALL)
  @JoinColumn(name = "job", referencedColumnName = "jobPostId")
  private JobPostActivity job;

  @Override
  public String toString() {
    return """
    JobSeekerSave{
      id=%d,
      userId=%s,
      job=%s
    }""".formatted(id, userId, job);
  }

}// end of JobSeekerSave class
