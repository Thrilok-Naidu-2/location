### Commands for Connecting to Kubernetes Cluster

```bash

# Create a user in Kubeconfig with credential of type token:  

kubectl config set-credentials centralservices --token='<token-from-above>'


#Create a context to associate a kubernets cluster with the user created in last step:  

kubectl config set-context dev --cluster=devk8s.mnsdigital.io --user=centralservices --namespace=centralservices


# To use this service account to run kubectl commands, switch to the newly created context: 
 
kubectl config use-context dev
```
