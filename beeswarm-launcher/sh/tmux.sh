#!/bin/bash

while getopts d:s: flag
do
    case "${flag}" in
        d) script=${OPTARG};;
        s) file=${OPTARG};;
        *) echo "Invalid parameter was provided!"; exit;
    esac
done

tmux new-window -t "${REALM_TYPE}" -n "${REALM_ID}" "bash $script -s $file"
tmux pipe-pane -o -t "${REALM_TYPE}:${REALM_ID}" "cat >> /home/matswuuu/beeswarm/dev/logs/${REALM_TYPE}:${REALM_ID}-$(date +%Y%m%d%H%M%S).log 2> /dev/null"