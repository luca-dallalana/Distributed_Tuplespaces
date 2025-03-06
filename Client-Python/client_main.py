import sys
import os
from typing import List
from client_service import ClientService
from command_processor import CommandProcessor
import logging

class ClientMain:


    @staticmethod
    def main(args: List[str]):
        print("Python Client")

        debug_mode = "--debug" in args
        if debug_mode:
            args.remove("--debug")  # Remove it to avoid interfering with argument positions

        # Set up logging based on debug flag
        logging.basicConfig(
            level=logging.DEBUG,
            format='%(message)s'
        )
        logger = logging.getLogger(__name__)

        # receive and print arguments
        logger.debug("Received {len(args)} arguments")
        print(f"Received {len(args)} arguments")
        for i, arg in enumerate(args):
            logger.debug(f"arg[{i}] = {arg}")

        # check arguments
        if len(args) < 2:
            print("Argument(s) missing!", file=sys.stderr)
            print("Usage: python3 client_main.py <host:port> <client_id>", file=sys.stderr)
            return

        # Get the host and port of the server or front-end
        host_port = args[0]
        client_id = args[1]

        parser = CommandProcessor(ClientService(host_port, client_id))
        parser.parse_input()


if __name__ == "__main__":
    ClientMain.main(sys.argv[1:])