#!/usr/bin/env bash

which curl ; echo $?
which wget ; echo $?

my_issue=`cat "$ID_PATH"`

curl -D- -u $JIRA_USER:$JIRA_PWD -X POST -d "{\"body\": \"$MSG\"}" -H "Content-Type: application/json" $JIRA_URL/$my_issue/comment

# wget -user $JIRA_USER -password $JIRA_PWD --method POST --header 'content-type: application/json' --body-data "{\"body\": \"$MSG\"}" $JIRA_URL/$my_issue/comment