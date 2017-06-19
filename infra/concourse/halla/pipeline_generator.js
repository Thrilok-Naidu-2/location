'use strict';
const fs = require('fs');
const halla = require('halla');
const pipeline_definitions = require('./pipeline_definitions');

let matching_pipeline = process.argv[2];

function create_yaml_for_pipeline(pipeline_name) {
    Object.keys(pipeline_definitions[pipeline_name]).forEach(pipeline => {
        let json_pipeline = pipeline_definitions[pipeline_name][pipeline];
        let pipeline_yaml = halla.build(json_pipeline);
        fs.writeFileSync("yml/"+pipeline_name+"/"+ pipeline + '.yml', pipeline_yaml);
        console.log("--> yml/"+pipeline_name+"/"+ pipeline + '.yml');
    });

}

if(matching_pipeline === 'all') {
    Object.keys(pipeline_definitions).forEach(pipeline_name => {
        console.log(pipeline_name);
        create_yaml_for_pipeline(pipeline_name);
    });

} else {
    console.log(matching_pipeline);
    create_yaml_for_pipeline(matching_pipeline);

}
console.log("DONE!");
