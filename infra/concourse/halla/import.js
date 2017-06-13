'use strict';
const fs = require('fs');
const halla = require('halla');

halla.concourse('dachs', 'https://ci.dachs.dog', 'mainframe-services')
    .then((logged_in_concourse) => {
        logged_in_concourse.importAllPipelines('imported-pipelines.js');
    });