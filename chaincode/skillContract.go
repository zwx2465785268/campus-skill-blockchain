package main

import (
"encoding/json"
"fmt"
"log"
"time"

"github.com/hyperledger/fabric-contract-api-go/contractapi"
)

type SmartContract struct {
contractapi.Contract
}

type Skill struct {
SkillID        string `json:"skillId"`
UserID         string `json:"userId"`
SkillName      string `json:"skillName"`
Description    string `json:"description"`
CertificateURL string `json:"certificateUrl"`
Status         string `json:"status"`
TeacherID      string `json:"teacherId"`
RejectReason   string `json:"rejectReason"`
SubmissionDate string `json:"submissionDate"`
VerifyDate     string `json:"verifyDate"`
}

type JobRecord struct {
JobID             string `json:"jobId"`
UserID            string `json:"userId"`
CompanyID         string `json:"companyId"`
Company           string `json:"company"`
JobTitle          string `json:"jobTitle"`
JobInfo           string `json:"jobInfo"`
EvaluationScore   int    `json:"evaluationScore"`
EvaluationComment string `json:"evaluationComment"`
Status            string `json:"status"`
ApplyDate         string `json:"applyDate"`
CompletionDate    string `json:"completionDate"`
}

type Credit struct {
UserID      string `json:"userId"`
CreditScore int    `json:"creditScore"`
LastUpdate  string `json:"lastUpdate"`
}

type HistoryRecord struct {
TxID      string `json:"txId"`
Timestamp string `json:"timestamp"`
Value     string `json:"value"`
}

func (s *SmartContract) CreateSkill(ctx contractapi.TransactionContextInterface, skillJSON string) (string, error) {
var skill Skill
if err := json.Unmarshal([]byte(skillJSON), &skill); err != nil {
return "", fmt.Errorf("failed to unmarshal skill: %v", err)
}
log.Printf("[CHAINCODE] CreateSkill request skillId=%s userId=%s skillName=%s", skill.SkillID, skill.UserID, skill.SkillName)
existing, _ := ctx.GetStub().GetState("SKILL_" + skill.SkillID)
if existing != nil {
return "", fmt.Errorf("skill with id %s already exists", skill.SkillID)
}
skill.Status = "待审核"
skill.SubmissionDate = time.Now().Format("2006-01-02 15:04:05")
skillBytes, err := json.Marshal(skill)
if err != nil {
return "", fmt.Errorf("failed to marshal skill: %v", err)
}
if err := ctx.GetStub().PutState("SKILL_"+skill.SkillID, skillBytes); err != nil {
return "", err
}
txID := ctx.GetStub().GetTxID()
log.Printf("[CHAINCODE] CreateSkill success skillId=%s txId=%s", skill.SkillID, txID)
return txID, nil
}

func (s *SmartContract) VerifySkill(ctx contractapi.TransactionContextInterface, skillID string, teacherID string, status string, rejectReason string) (string, error) {
log.Printf("[CHAINCODE] VerifySkill request skillId=%s reviewerId=%s status=%s", skillID, teacherID, status)
skillBytes, err := ctx.GetStub().GetState("SKILL_" + skillID)
if err != nil {
return "", fmt.Errorf("failed to read skill: %v", err)
}
var skill Skill
if skillBytes == nil {
skill = Skill{
SkillID:        skillID,
Status:         "待审核",
SubmissionDate: time.Now().Format("2006-01-02 15:04:05"),
}
} else {
if err := json.Unmarshal(skillBytes, &skill); err != nil {
return "", fmt.Errorf("failed to unmarshal skill: %v", err)
}
}
skill.Status = status
skill.TeacherID = teacherID
skill.RejectReason = rejectReason
skill.VerifyDate = time.Now().Format("2006-01-02 15:04:05")
updatedBytes, err := json.Marshal(skill)
if err != nil {
return "", fmt.Errorf("failed to marshal skill: %v", err)
}
if err := ctx.GetStub().PutState("SKILL_"+skillID, updatedBytes); err != nil {
return "", err
}
txID := ctx.GetStub().GetTxID()
log.Printf("[CHAINCODE] VerifySkill success skillId=%s status=%s txId=%s", skillID, status, txID)
return txID, nil
}

func (s *SmartContract) AddJobRecord(ctx contractapi.TransactionContextInterface, jobJSON string) (string, error) {
var job JobRecord
if err := json.Unmarshal([]byte(jobJSON), &job); err != nil {
return "", fmt.Errorf("failed to unmarshal job: %v", err)
}
log.Printf("[CHAINCODE] AddJobRecord request jobId=%s userId=%s companyId=%s jobTitle=%s", job.JobID, job.UserID, job.CompanyID, job.JobTitle)
existing, _ := ctx.GetStub().GetState("JOB_" + job.JobID)
if existing != nil {
return "", fmt.Errorf("job record with id %s already exists", job.JobID)
}
job.Status = "进行中"
job.ApplyDate = time.Now().Format("2006-01-02 15:04:05")
jobBytes, err := json.Marshal(job)
if err != nil {
return "", fmt.Errorf("failed to marshal job: %v", err)
}
if err := ctx.GetStub().PutState("JOB_"+job.JobID, jobBytes); err != nil {
return "", err
}
txID := ctx.GetStub().GetTxID()
log.Printf("[CHAINCODE] AddJobRecord success jobId=%s txId=%s", job.JobID, txID)
return txID, nil
}

func (s *SmartContract) EvaluateUser(ctx contractapi.TransactionContextInterface, jobID string, score int, comment string) (string, error) {
log.Printf("[CHAINCODE] EvaluateUser request jobId=%s score=%d", jobID, score)
jobBytes, err := ctx.GetStub().GetState("JOB_" + jobID)
if err != nil {
return "", fmt.Errorf("failed to read job: %v", err)
}
if jobBytes == nil {
return "", fmt.Errorf("job record %s not found", jobID)
}
var job JobRecord
if err := json.Unmarshal(jobBytes, &job); err != nil {
return "", fmt.Errorf("failed to unmarshal job: %v", err)
}
job.EvaluationScore = score
job.EvaluationComment = comment
job.Status = "已完成"
job.CompletionDate = time.Now().Format("2006-01-02 15:04:05")
updatedJobBytes, err := json.Marshal(job)
if err != nil {
return "", fmt.Errorf("failed to marshal job: %v", err)
}
if err := ctx.GetStub().PutState("JOB_"+jobID, updatedJobBytes); err != nil {
return "", err
}
creditBytes, err := ctx.GetStub().GetState("CREDIT_" + job.UserID)
var credit Credit
if creditBytes != nil {
if err := json.Unmarshal(creditBytes, &credit); err != nil {
return "", fmt.Errorf("failed to unmarshal credit: %v", err)
}
newScore := credit.CreditScore + score
if newScore > 100 {
newScore = 100
}
if newScore < 0 {
newScore = 0
}
credit.CreditScore = newScore
} else {
credit = Credit{
UserID:      job.UserID,
CreditScore: 70 + score,
}
if credit.CreditScore > 100 {
credit.CreditScore = 100
}
}
credit.LastUpdate = time.Now().Format("2006-01-02 15:04:05")
creditJSON, err := json.Marshal(credit)
if err != nil {
return "", fmt.Errorf("failed to marshal credit: %v", err)
}
if err := ctx.GetStub().PutState("CREDIT_"+job.UserID, creditJSON); err != nil {
return "", err
}
txID := ctx.GetStub().GetTxID()
log.Printf("[CHAINCODE] EvaluateUser success jobId=%s userId=%s newCredit=%d txId=%s", jobID, job.UserID, credit.CreditScore, txID)
return txID, nil
}

func (s *SmartContract) QuerySkill(ctx contractapi.TransactionContextInterface, skillID string) (*Skill, error) {
log.Printf("[CHAINCODE] QuerySkill skillId=%s", skillID)
skillBytes, err := ctx.GetStub().GetState("SKILL_" + skillID)
if err != nil {
return nil, fmt.Errorf("failed to read skill: %v", err)
}
if skillBytes == nil {
return nil, fmt.Errorf("skill %s not found", skillID)
}
var skill Skill
if err := json.Unmarshal(skillBytes, &skill); err != nil {
return nil, fmt.Errorf("failed to unmarshal skill: %v", err)
}
return &skill, nil
}

func (s *SmartContract) QueryJobRecord(ctx contractapi.TransactionContextInterface, jobID string) (*JobRecord, error) {
log.Printf("[CHAINCODE] QueryJobRecord jobId=%s", jobID)
jobBytes, err := ctx.GetStub().GetState("JOB_" + jobID)
if err != nil {
return nil, fmt.Errorf("failed to read job: %v", err)
}
if jobBytes == nil {
return nil, fmt.Errorf("job record %s not found", jobID)
}
var job JobRecord
if err := json.Unmarshal(jobBytes, &job); err != nil {
return nil, fmt.Errorf("failed to unmarshal job: %v", err)
}
return &job, nil
}

func (s *SmartContract) QueryUserCredit(ctx contractapi.TransactionContextInterface, userID string) (*Credit, error) {
log.Printf("[CHAINCODE] QueryUserCredit userId=%s", userID)
creditBytes, err := ctx.GetStub().GetState("CREDIT_" + userID)
if err != nil {
return nil, fmt.Errorf("failed to read credit: %v", err)
}
if creditBytes == nil {
return &Credit{
UserID:      userID,
CreditScore: 70,
LastUpdate:  time.Now().Format("2006-01-02 15:04:05"),
}, nil
}
var credit Credit
if err := json.Unmarshal(creditBytes, &credit); err != nil {
return nil, fmt.Errorf("failed to unmarshal credit: %v", err)
}
return &credit, nil
}

func (s *SmartContract) QuerySkillsByUser(ctx contractapi.TransactionContextInterface, userID string) ([]*Skill, error) {
log.Printf("[CHAINCODE] QuerySkillsByUser userId=%s", userID)
queryString := fmt.Sprintf(`{"selector":{"userId":"%s"}}`, userID)
resultsIterator, err := ctx.GetStub().GetQueryResult(queryString)
if err != nil {
return nil, fmt.Errorf("failed to query skills: %v", err)
}
defer resultsIterator.Close()
var skills []*Skill
for resultsIterator.HasNext() {
queryResponse, err := resultsIterator.Next()
if err != nil {
return nil, err
}
var skill Skill
if err := json.Unmarshal(queryResponse.Value, &skill); err != nil {
return nil, err
}
skills = append(skills, &skill)
}
return skills, nil
}

func (s *SmartContract) QueryJobsByUser(ctx contractapi.TransactionContextInterface, userID string) ([]*JobRecord, error) {
log.Printf("[CHAINCODE] QueryJobsByUser userId=%s", userID)
queryString := fmt.Sprintf(`{"selector":{"userId":"%s"}}`, userID)
resultsIterator, err := ctx.GetStub().GetQueryResult(queryString)
if err != nil {
return nil, fmt.Errorf("failed to query jobs: %v", err)
}
defer resultsIterator.Close()
var jobs []*JobRecord
for resultsIterator.HasNext() {
queryResponse, err := resultsIterator.Next()
if err != nil {
return nil, err
}
var job JobRecord
if err := json.Unmarshal(queryResponse.Value, &job); err != nil {
return nil, err
}
jobs = append(jobs, &job)
}
return jobs, nil
}

func (s *SmartContract) QueryAllSkills(ctx contractapi.TransactionContextInterface) ([]*Skill, error) {
	log.Printf("[CHAINCODE] QueryAllSkills")
	resultsIterator, err := ctx.GetStub().GetQueryResult(`{"selector":{}}`)
	if err != nil {
		return nil, fmt.Errorf("failed to query all skills: %v", err)
	}
	defer resultsIterator.Close()
	var skills []*Skill
	for resultsIterator.HasNext() {
		queryResponse, err := resultsIterator.Next()
		if err != nil {
			return nil, err
		}
		var skill Skill
		if err := json.Unmarshal(queryResponse.Value, &skill); err != nil {
			return nil, err
		}
		skills = append(skills, &skill)
	}
	return skills, nil
}

func (s *SmartContract) QueryAllJobs(ctx contractapi.TransactionContextInterface) ([]*JobRecord, error) {
	log.Printf("[CHAINCODE] QueryAllJobs")
	resultsIterator, err := ctx.GetStub().GetQueryResult(`{"selector":{}}`)
	if err != nil {
		return nil, fmt.Errorf("failed to query all jobs: %v", err)
	}
	defer resultsIterator.Close()
	var jobs []*JobRecord
	for resultsIterator.HasNext() {
		queryResponse, err := resultsIterator.Next()
		if err != nil {
			return nil, err
		}
		var job JobRecord
		if err := json.Unmarshal(queryResponse.Value, &job); err != nil {
			return nil, err
		}
		jobs = append(jobs, &job)
	}
	return jobs, nil
}

func (s *SmartContract) GetSkillHistory(ctx contractapi.TransactionContextInterface, skillID string) ([]*HistoryRecord, error) {
log.Printf("[CHAINCODE] GetSkillHistory skillId=%s", skillID)
resultsIterator, err := ctx.GetStub().GetHistoryForKey("SKILL_" + skillID)
if err != nil {
return nil, fmt.Errorf("failed to get history: %v", err)
}
defer resultsIterator.Close()
var records []*HistoryRecord
for resultsIterator.HasNext() {
queryResponse, err := resultsIterator.Next()
if err != nil {
return nil, err
}
record := &HistoryRecord{
TxID:      queryResponse.TxId,
Timestamp: time.Unix(queryResponse.Timestamp.GetSeconds(), 0).Format("2006-01-02 15:04:05"),
Value:     string(queryResponse.Value),
}
records = append(records, record)
}
return records, nil
}

func main() {
chaincode, err := contractapi.NewChaincode(&SmartContract{})
if err != nil {
fmt.Printf("Error creating chaincode: %s", err)
return
}
if err := chaincode.Start(); err != nil {
fmt.Printf("Error starting chaincode: %s", err)
}
}
