#!/bin/bash

set -e

FLUME_HOME=/opt/flume
FLUME_CONF_DIR=${FLUME_CONF_DIR:-/opt/flume/}
FLUME_CONF_FILE=${FLUME_CONF_FILE:-/opt/flume/flume-config.conf}


$FLUME_HOME/bin/flume-ng agent -c ${FLUME_CONF_DIR} -f ${FLUME_CONF_FILE} -n a1 -Dflume.root.logger=INFO,console