/**
Temporary fix for the "shred_file: WARNING: ..." message that gets pulled into generated pipelines.
 */

const blackbox = require('node-blackbox');
const loadEncryptedContent = (fileName) => {
    var content =  blackbox.loadEncryptedContent(fileName);
      return content.substring(0, content.indexOf("shred_file: WARNING:"));
};

module.exports = {
    loadEncryptedContent: loadEncryptedContent
}