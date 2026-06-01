# Spring Boot Lambda HTTP NPE Demo

This project deploys a Spring Boot 3 Java 17 application to AWS Lambda and exposes it through a Lambda Function URL.

It provides an HTTP endpoint that intentionally throws a `NullPointerException` and writes an `ERROR` log line to CloudWatch Logs.

## Endpoints

- `GET /health` - returns a health response
- `GET /trigger-npe` - logs an ERROR and throws NullPointerException

The log line is:

```text
ERROR DevOpsAgentTestFailure: simulated NullPointerException in Spring Boot Lambda HTTP endpoint
```

Use the generated CloudWatch log group as `ExistingApplicationLogGroupName` in the DevOps Agent automation stack.

## Build

```bash
mvn clean package
```

Output JAR:

```text
target/spring-boot-lambda-http-npe-1.0.0.jar
```

## Upload JAR to S3

```bash
aws s3 mb s3://YOUR_BUCKET_NAME --region eu-central-1

aws s3 cp target/spring-boot-lambda-http-npe-1.0.0.jar \
  s3://YOUR_BUCKET_NAME/spring-boot-lambda-http-npe-1.0.0.jar \
  --region eu-central-1
```

## Deploy with CloudFormation

```bash
aws cloudformation deploy \
  --stack-name spring-boot-lambda-http-npe \
  --template-file template.yaml \
  --capabilities CAPABILITY_NAMED_IAM \
  --parameter-overrides \
    ProjectName=spring-boot-lambda-http-npe \
    JarS3Bucket=YOUR_BUCKET_NAME \
    JarS3Key=spring-boot-lambda-http-npe-1.0.0.jar \
    FunctionUrlAuthType=NONE \
  --region eu-central-1
```

## Get URLs

```bash
aws cloudformation describe-stacks \
  --stack-name spring-boot-lambda-http-npe \
  --region eu-central-1 \
  --query "Stacks[0].Outputs" \
  --output table
```

## Test

```bash
curl https://FUNCTION_URL/health
curl https://FUNCTION_URL/trigger-npe
```

Lambda Function URLs are HTTPS endpoints managed by AWS. The application handles HTTP-style GET endpoints, but the public Function URL itself uses HTTPS.

## Check logs

```bash
aws logs tail /aws/lambda/spring-boot-lambda-http-npe --follow --region eu-central-1
```

## DevOps Agent stack configuration

Set this in your DevOps Agent automation CloudFormation stack:

```text
ExistingApplicationLogGroupName=/aws/lambda/spring-boot-lambda-http-npe
```

Then call:

```bash
curl https://FUNCTION_URL/trigger-npe
```

Expected flow:

```text
Lambda logs ERROR + NullPointerException
  -> CloudWatch metric filter matches "ERROR"
  -> CloudWatch Alarm goes ALARM
  -> EventBridge calls DevOps Agent trigger Lambda
  -> AWS DevOps Agent starts investigation
  -> Investigation Completed event
  -> Step Functions
  -> Bedrock patch generation
  -> GitHub branch, commit, PR
```
