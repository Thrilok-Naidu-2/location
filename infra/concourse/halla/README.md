# Generating Concourse pipelines with halla
Due to a large amount of pipeline duplication across the services its nessasary to try and reduce this as much as possible.
Halla is a JS module that can import your concourse pipelines and turn them into JSON from this point ist a lot easier to breakdown
the pipeline and break out common duplication.

###Layout
The layout is as follows:
```
├── README.md
├── config
│   ├── common.js --> "common misk items, also returns config,components & jobs"
│   ├── component.js --> "common components"
│   ├── config.js --> "config file for all variables (normally params and credentials)"
│   ├── credentials.properties.gpg --> "Encrypted credentials"
│   ├── jobs.js --> "common Jobs"
│   └── keys --> "Encrypted Keys"
├── import.js --> "Node Importer script"
├── node_modules --> "npm modules folder"
├── package.json --> "npm modules config"
├── pipelines.js --> "generatable pipelines config"
├── pipeline_generator.js --> "Node script to generate yml pipelines"
├── pipelines --> "folder containing pipeline definitions"
├── utils
│   └── blackbox_fix.js --> "Temportary fix for blackbox decryption"
└── yml --> "generated YML"

```

## Installation
Requirements:
* Node
* NPM
* blackbox (you setup as admin)

**instructions**
 1) `npm install`
 2) Done!

### Generating pipelines
For safety we generate our pipelines into .yml files first and then upload them in fly. this allows for visual inspection.

We use blackbox to decrypt the keys in memory, for some reason it does not ask you the password when you run the generator 
so its always good to do a `blackbox_cat` on a random encrypted file to use your password. Blackbox then gives you a short 
period where you can run the generator.

**Running the generator**
```
node pipeline_generator <pipeline>
```
The pipeline is defined by the name you give the config in `pipelines.js`

**Generating all pipelines**

simple use `all` as your pipeline


###Notes

**Errors and fixes**
 ```
 gpg: decryption failed: No secret key
     at checkExecSyncError (child_process.js:490:13)
 ```
 You either arn't setup as a admin or you haven't run a random `blackbox_cat` to use unlock blackbox
 
 ```
 undefined
 /Users/c2444781/Documents/location-service/infra/concourse/halla/pipeline_generator.js:9
     Object.keys(pipeline_definitions[pipeline_name]).forEach(pipeline => {
            ^
 
 TypeError: Cannot convert undefined or null to object


 ```
 No parameter provided.
 
 *please add more common ones as you find them*
 
 
 
 








