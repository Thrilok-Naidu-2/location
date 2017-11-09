{{/*
Common helper templates/"functions" for use in the other files in this directory.
/*}}

{{/*
Expand the locationName of the chart.
*/}}
{{- define "locationName" -}}
{{- default .Chart.Name .Values.nameOverride | trunc 63 | trimSuffix "-" -}}
{{- end -}}

{{/*
Create a default fully qualified app locationName.

We truncate at 63 chars because some Kubernetes locationName fields are limited to this (by the DNS naming spec).

If the chart locationName is the same as the release locationName then don't include both
*/}}
{{- define "fullname" -}}
{{- $locationName := default .Chart.Name .Values.nameOverride -}}
{{- $locationName -}}
{{- end -}}

{{/*
Built full docker image locationName, including sha reference or tag
*/}}
{{- define "docker-image" -}}
{{- if hasKey .Values "dockerTag" -}}
  {{- printf "%s:%s" .Values.dockerImage (.Values.dockerTag) | quote -}}
{{- else -}}
  {{- printf "%s:%s" .Values.dockerImage (default .Values.dockerTag "latest") | quote -}}
{{- end -}}
{{- end -}}
