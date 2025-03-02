import sys

sys.path.append("../Contract/target/generated-sources/protobuf/python")
import grpc
import TupleSpaces_pb2 as tuplespaces_pb2
import TupleSpaces_pb2_grpc as tuplespaces_pb2_grpc


class ClientService:
    def __init__(self, host_port: str, client_id: int):
        pass
        # TODO: Create channel/stub for each server
        self.client_id = client_id
        with grpc.insecure_channel(host_port) as channel:
            stub = tuplespaces_pb2_grpc.TupleSpacesStub(channel)

    # TODO: Implement individual methods for each remote operation of the TupleSpaces service
    def read(self, tuple: str):
        request = tuplespaces_pb2.ReadRequest(tuple=tuple)
        response = self.stub.read(request)
        return response

    def put(self, tuple: str):
        request = tuplespaces_pb2.PutRequest()
        response = self.stub.put(request)
        print("tuple was inserted")

    def take(self, tuple: str):
        request = tuplespaces_pb2.TakeRequest(tuple=tuple)
        response = self.stub.take(request)
        return response

    def getTupleSpacesState(self):
        request = tuplespaces_pb2.getTupleSpacesState()
        response = self.stub.getTupleSpacesState(request)
        return response