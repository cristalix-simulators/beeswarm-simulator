#!/bin/bash

while getopts d:s:p: flag
do
    case "${flag}" in
        d) script=${OPTARG};;
        s) file=${OPTARG};;
        p) logsDirectory=${OPTARG};;
        *) echo "Invalid parameter was provided!"; exit;
    esac
done

tmux new-window -t "${REALM_TYPE}" -n "${REALM_ID}" "bash $script -s $file"
tmux pipe-pane -o -t "${REALM_TYPE}:${REALM_ID}" "cat >> $logsDirectory/${REALM_TYPE}:${REALM_ID}-$(date +%Y-%m-%dT%H:%M:%S)}.log 2> /dev/null"