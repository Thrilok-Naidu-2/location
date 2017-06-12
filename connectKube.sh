#!/usr/bin/env bash

echo $1
blackbox_decrypt_all_files

if [[ $1 == "stage" ]]
then
echo "Connecting to  $1"
export KUBECONFIG=./infra/k8s/staging-kubeconfig.yaml;kubectl config set-context stage --namespace=centralservices-staging

elif [[ $1 == "dev" ]]

then
echo "Connecting to  $1"
export KUBECONFIG=./infra/k8s/dev-kubeconfig.yaml;kubectl config set-context dev --namespace=centralservices

fi
